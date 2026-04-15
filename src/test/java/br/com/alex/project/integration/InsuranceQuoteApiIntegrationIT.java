package br.com.alex.project.integration;

import br.com.alex.project.infrastructure.persistence.InsuranceQuoteRepository;
import br.com.alex.project.util.TestFixtures;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.stubFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@DisplayName("Insurance Quote REST API Integration Tests")
class InsuranceQuoteApiIntegrationIT extends AbstractIntegrationIT {

    private static final String PRODUCT_ID = TestFixtures.PRODUCT_ID.toString();
    private static final String OFFER_ID = TestFixtures.OFFER_ID.toString();

    @Autowired
    InsuranceQuoteRepository quoteRepository;

    @BeforeEach
    void cleanDatabase() {
        quoteRepository.deleteAll();
    }

    // -------------------------------------------------------------------------
    // POST /insurance-quotes - happy path
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /insurance-quotes - valid request returns 201 and persists quote in MongoDB")
    void givenValidRequest_whenCreateQuote_thenReturns201AndPersistsQuote() {
        stubActiveProduct();
        stubActiveOffer();

        given()
                .contentType(ContentType.JSON)
                .body(TestFixtures.validInsuranceQuoteRequestJson())
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(201);

        var saved = quoteRepository.findAll();
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).productId()).isEqualTo(PRODUCT_ID);
        assertThat(saved.get(0).offerId()).isEqualTo(OFFER_ID);
        assertThat(saved.get(0).category()).isEqualTo("HOME");
        assertThat(saved.get(0).id()).isNotNull();
    }

    // -------------------------------------------------------------------------
    // POST /insurance-quotes - validation / business rule errors
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /insurance-quotes - product not found returns 422")
    void givenProductNotFound_whenCreateQuote_thenReturns422() {
        stubFor(get(urlPathEqualTo("/products/" + PRODUCT_ID))
                .willReturn(aResponse().withStatus(404)));
        stubActiveOffer();

        given()
                .contentType(ContentType.JSON)
                .body(TestFixtures.validInsuranceQuoteRequestJson())
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(422)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("POST /insurance-quotes - offer not found returns 422")
    void givenOfferNotFound_whenCreateQuote_thenReturns422() {
        stubActiveProduct();
        stubFor(get(urlPathEqualTo("/offers/" + OFFER_ID))
                .willReturn(aResponse().withStatus(404)));

        given()
                .contentType(ContentType.JSON)
                .body(TestFixtures.validInsuranceQuoteRequestJson())
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(422)
                .body("message", notNullValue());
    }

    @Test
    @DisplayName("POST /insurance-quotes - inactive product returns 422 with 'Inactive product' message")
    void givenInactiveProduct_whenCreateQuote_thenReturns422WithMessage() {
        stubFor(get(urlPathEqualTo("/products/" + PRODUCT_ID))
                .willReturn(okJson(productJson(false))));
        stubActiveOffer();

        given()
                .contentType(ContentType.JSON)
                .body(TestFixtures.validInsuranceQuoteRequestJson())
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(422)
                .body("message", containsString("Inactive product"));
    }

    @Test
    @DisplayName("POST /insurance-quotes - inactive offer returns 422 with 'Inactive offer' message")
    void givenInactiveOffer_whenCreateQuote_thenReturns422WithMessage() {
        stubActiveProduct();
        stubFor(get(urlPathEqualTo("/offers/" + OFFER_ID))
                .willReturn(okJson(offerJson(false))));

        given()
                .contentType(ContentType.JSON)
                .body(TestFixtures.validInsuranceQuoteRequestJson())
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(422)
                .body("message", containsString("Inactive offer"));
    }

    @Test
    @DisplayName("POST /insurance-quotes - missing required field (product_id) returns 400")
    void givenMissingProductId_whenCreateQuote_thenReturns400() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "offer_id": "%s",
                            "category": "HOME",
                            "total_monthly_premium_amount": 100,
                            "total_coverage_amount": 600000,
                            "coverages": {"Fire": 500000, "Natural disasters": 100000},
                            "assistances": ["24h Locksmith"],
                            "customer": {
                                "document_number": "36205578900",
                                "name": "John Wick",
                                "type": "NATURAL",
                                "gender": "MALE",
                                "date_of_birth": "1973-05-02",
                                "email": "johnwick@gmail.com",
                                "phone_number": 11950503030
                            }
                        }
                        """.formatted(OFFER_ID))
            .when()
                .post("/insurance-quotes")
            .then()
                .statusCode(400);
    }

    // -------------------------------------------------------------------------
    // GET /insurance-quotes/{id}
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("GET /insurance-quotes/{id} - existing quote returns 200 with quote data")
    void givenExistingQuote_whenGetQuote_thenReturns200WithData() {
        quoteRepository.save(TestFixtures.quoteDocument());

        given()
            .when()
                .get("/insurance-quotes/" + TestFixtures.QUOTE_ID)
            .then()
                .statusCode(200)
                .body("id", equalTo(TestFixtures.QUOTE_ID.intValue()))
                .body("product_id", equalTo(PRODUCT_ID))
                .body("offer_id", equalTo(OFFER_ID))
                .body("category", equalTo("HOME"));
    }

    @Test
    @DisplayName("GET /insurance-quotes/{id} - non-existing id returns 404")
    void givenNonExistingId_whenGetQuote_thenReturns404() {
        given()
            .when()
                .get("/insurance-quotes/9999")
            .then()
                .statusCode(404);
    }

    // -------------------------------------------------------------------------
    // POST /insurance-quotes/events
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("POST /insurance-quotes/events - valid event returns 202")
    void givenValidEvent_whenPublishEvent_thenReturns202() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        {
                            "id": 1,
                            "productId": "%s",
                            "offerId": "%s",
                            "category": "HOME",
                            "totalMonthlyPremiumAmount": 100,
                            "totalCoverageAmount": 600000,
                            "coverages": {"Fire": 500000, "Natural disasters": 100000},
                            "assistances": ["24h Locksmith"]
                        }
                        """.formatted(PRODUCT_ID, OFFER_ID))
            .when()
                .post("/insurance-quotes/events")
            .then()
                .statusCode(202);
    }

    // -------------------------------------------------------------------------
    // WireMock stub helpers
    // -------------------------------------------------------------------------

    private void stubActiveProduct() {
        stubFor(get(urlPathEqualTo("/products/" + PRODUCT_ID))
                .willReturn(okJson(productJson(true))));
    }

    private void stubActiveOffer() {
        stubFor(get(urlPathEqualTo("/offers/" + OFFER_ID))
                .willReturn(okJson(offerJson(true))));
    }

    private String productJson(boolean active) {
        return """
                {
                    "id": "%s",
                    "name": "Seguro de Vida",
                    "created_at": "2024-01-01T10:00:00Z",
                    "active": %b,
                    "offers": ["%s"]
                }
                """.formatted(PRODUCT_ID, active, OFFER_ID);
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
                """.formatted(OFFER_ID, PRODUCT_ID, active);
    }
}
