package br.com.alex.project.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.verify;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

import br.com.alex.project.infrastructure.persistence.InsuranceQuoteRepository;
import br.com.alex.project.util.TestFixtures;
import com.github.tomakehurst.wiremock.WireMockServer;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cache.CacheManager;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.activemq.ActiveMQContainer;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.lifecycle.Startables;

/**
 * Integration tests for resilience patterns: Circuit Breaker, Retry and Cache.
 * <p>
 * This class deliberately does NOT extend AbstractIntegrationIT because that base
 * class disables the circuit breaker (spring.cloud.openfeign.circuitbreaker.enabled=false)
 * and the cache (spring.cache.type=none) — both required here.
 * <p>
 * CB configuration is overridden for test speed:
 * - sliding-window-size=5 (instead of 10) — fills window faster
 * - failure-rate-threshold=100 — all 5 must fail to open the CB
 * - wait-duration-in-open-state=2s (instead of 15s) — shorter recovery window
 * <p>
 * Retry wait is reduced to 100ms (flat, no exponential backoff) to avoid slow tests.
 */
@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
        "clients.product.url=http://localhost:${wiremock.server.port}",
        "clients.offer.url=http://localhost:${wiremock.server.port}",
        "spring.cache.type=caffeine",
        "spring.cloud.openfeign.circuitbreaker.enabled=true",
        "spring.cloud.openfeign.circuitbreaker.group.enabled=true",
        "resilience4j.circuitbreaker.configs.default.sliding-window-size=5",
        "resilience4j.circuitbreaker.configs.default.minimum-number-of-calls=5",
        "resilience4j.circuitbreaker.configs.default.failure-rate-threshold=100",
        "resilience4j.circuitbreaker.configs.default.wait-duration-in-open-state=2s",
        "resilience4j.retry.configs.default.wait-duration=100ms",
        "resilience4j.retry.configs.default.enable-exponential-backoff=false",
        "resilience4j.retry.configs.default.retry-exceptions=java.io.IOException,feign.RetryableException,feign.FeignException"
    }
)
@AutoConfigureWireMock(port = 0)
@DisplayName("Resilience Integration Tests — Circuit Breaker, Retry e Cache")
class ResilienceIT {

  static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0");
  static final ActiveMQContainer ACTIVEMQ = new ActiveMQContainer("apache/activemq-classic:5.18.3");

  static {
    Startables.deepStart(MONGO, ACTIVEMQ).join();
  }

  @DynamicPropertySource
  static void configureContainerProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.data.mongodb.uri", () -> MONGO.getConnectionString() + "/insurance_resilience_test");
    registry.add("spring.activemq.broker-url", ACTIVEMQ::getBrokerUrl);
    registry.add("spring.activemq.user", () -> "admin");
    registry.add("spring.activemq.password", () -> "admin");
  }

  @LocalServerPort
  int port;

  @Autowired
  WireMockServer wireMockServer;

  @Autowired
  CacheManager cacheManager;

  @Autowired
  CircuitBreakerRegistry circuitBreakerRegistry;

  @Autowired
  InsuranceQuoteRepository quoteRepository;

  private static final String PRODUCT_PATH = "/products/" + TestFixtures.PRODUCT_ID;
  private static final String OFFER_PATH = "/offers/" + TestFixtures.OFFER_ID;

  @BeforeEach
  void setUp() {
    RestAssured.port = port;
    wireMockServer.resetAll();
    cacheManager.getCacheNames()
        .forEach(name -> Objects.requireNonNull(cacheManager.getCache(name)).clear());
    circuitBreakerRegistry.getAllCircuitBreakers()
        .forEach(CircuitBreaker::reset);
    quoteRepository.deleteAll();
  }

  // =========================================================================
  // Circuit Breaker
  // =========================================================================

  /**
   * Flow:
   * - 5 calls with product returning 404 → FeignException.NotFound propagates through CB
   * (recorded as failure); gateway catches it and returns Optional.empty() → 422
   * - After 5 failures: failure-rate = 100% = threshold → CB transitions to OPEN
   * - 6th call: CB throws CallNotPermittedException before HTTP is attempted
   * → GlobalExceptionHandler maps it to 503
   * - WireMock must have received exactly 5 requests (the 6th was blocked by CB)
   */
  @Test
  @DisplayName("Circuit breaker opens after 5 product failures and blocks subsequent calls with 503")
  void givenProductService404Repeatedly_whenSlidingWindowFull_thenCircuitBreakerOpensAndReturns503() {
    stubFor(get(urlPathEqualTo(PRODUCT_PATH))
        .willReturn(aResponse().withStatus(404)));

    for (int i = 0; i < 5; i++) {
      given()
          .contentType(ContentType.JSON)
          .body(TestFixtures.validInsuranceQuoteRequestJson())
          .when()
          .post("/insurance-quotes")
          .then()
          .statusCode(422);
    }

    given()
        .contentType(ContentType.JSON)
        .body(TestFixtures.validInsuranceQuoteRequestJson())
        .when()
        .post("/insurance-quotes")
        .then()
        .statusCode(503)
        .body("message", containsString("unavailable"));

    verify(5, getRequestedFor(urlPathEqualTo(PRODUCT_PATH)));
  }

  // =========================================================================
  // Cache
  // =========================================================================

  /**
   * Flow:
   * - Request 1: cache miss for product and offer → WireMock called once each → results cached
   * - Request 2: cache hit for both → WireMock not called again
   * - WireMock must have received exactly 1 request per external endpoint
   */
  @Test
  @DisplayName("Cache prevents duplicate calls to external services for the same product and offer IDs")
  void givenTwoQuotesWithSameProductAndOffer_whenCacheEnabled_thenEachExternalServiceCalledOnce() {
    stubFor(get(urlPathEqualTo(PRODUCT_PATH))
        .willReturn(okJson(productJson(true))));
    stubFor(get(urlPathEqualTo(OFFER_PATH))
        .willReturn(okJson(offerJson(true))));

    given()
        .contentType(ContentType.JSON)
        .body(TestFixtures.validInsuranceQuoteRequestJson())
        .when()
        .post("/insurance-quotes")
        .then()
        .statusCode(201);

    given()
        .contentType(ContentType.JSON)
        .body(TestFixtures.validInsuranceQuoteRequestJson())
        .when()
        .post("/insurance-quotes")
        .then()
        .statusCode(201);

    verify(1, getRequestedFor(urlPathEqualTo(PRODUCT_PATH)));
    verify(1, getRequestedFor(urlPathEqualTo(OFFER_PATH)));
  }

  // =========================================================================
  // WireMock stub helpers
  // =========================================================================

  private String productJson(boolean active) {
    return """
        {
            "id": "%s",
            "name": "Seguro de Vida",
            "created_at": "2024-01-01T10:00:00Z",
            "active": %b,
            "offers": ["%s"]
        }
        """.formatted(TestFixtures.PRODUCT_ID, active, TestFixtures.OFFER_ID);
  }

  private String offerJson(boolean active) {
    return """
        {
            "id": "%s",
            "product_id": "%s",
            "name": "Oferta Especial",
            "created_at": "2024-01-01T10:00:00Z",
            "active": %b,
            "coverages": {
                "Fire": 500000,
                "Natural disasters": 600000
            },
            "assistances": ["24h Locksmith", "Electrical assistance"],
            "monthly_premium_amount": {
                "max_amount": 200,
                "min_amount": 50,
                "suggested_amount": 100
            }
        }
        """.formatted(TestFixtures.OFFER_ID, TestFixtures.PRODUCT_ID, active);
  }
}
