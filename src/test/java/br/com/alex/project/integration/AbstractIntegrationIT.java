package br.com.alex.project.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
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

import java.util.Objects;

/**
 * Base class for integration tests.
 *
 * Uses the Singleton Container pattern (no @Testcontainers) so both MongoDB and
 * ActiveMQ start once for the entire test suite and are stopped by Ryuk on JVM exit.
 *
 * Frameworks used:
 * - TestContainers: real MongoDB and ActiveMQ instances in Docker
 * - Spring Cloud Contract WireMock: HTTP stub server for Feign clients
 * - RestAssured: fluent HTTP client for asserting REST endpoints
 * - Awaitility (bundled in spring-boot-starter-test): async assertion helper for JMS tests
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "clients.product.url=http://localhost:${wiremock.server.port}",
                "clients.offer.url=http://localhost:${wiremock.server.port}",
                "spring.cache.type=none",
                "spring.cloud.openfeign.circuitbreaker.enabled=false"
        }
)
@AutoConfigureWireMock(port = 0)
abstract class AbstractIntegrationIT {

    static final MongoDBContainer MONGO = new MongoDBContainer("mongo:7.0");
    static final ActiveMQContainer ACTIVEMQ = new ActiveMQContainer("apache/activemq-classic:5.18.3");

    static {
        Startables.deepStart(MONGO, ACTIVEMQ).join();
    }

    @DynamicPropertySource
    static void configureContainerProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", () -> MONGO.getConnectionString() + "/insurance_test");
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

    @BeforeEach
    void setUpBase() {
        RestAssured.port = port;
        wireMockServer.resetAll();

        cacheManager.getCacheNames()
                .forEach(name -> Objects.requireNonNull(cacheManager.getCache(name)).clear());
    }
}
