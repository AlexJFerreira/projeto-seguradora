package br.com.alex.project.util;

import br.com.alex.project.core.domain.Customer;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.domain.InsuranceQuoteResult;
import br.com.alex.project.core.domain.MonthlyPremiumAmount;
import br.com.alex.project.core.domain.Offer;
import br.com.alex.project.core.domain.PolicyIssuedEvent;
import br.com.alex.project.core.domain.Product;
import br.com.alex.project.infrastructure.client.dto.MonthlyPremiumAmountResponse;
import br.com.alex.project.infrastructure.client.dto.OfferResponse;
import br.com.alex.project.infrastructure.client.dto.ProductResponse;
import br.com.alex.project.infrastructure.persistence.document.CustomerDocument;
import br.com.alex.project.infrastructure.persistence.document.InsuranceQuoteDocument;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class TestFixtures {

    public static final UUID PRODUCT_ID = UUID.fromString("1b2da7cc-b367-4196-8a78-9cfeec21f587");
    public static final UUID OFFER_ID = UUID.fromString("adc56d77-348c-4bf0-a9f2-0cb8d7c70c56");
    public static final Long QUOTE_ID = 1L;

    private static final OffsetDateTime CREATED_AT = OffsetDateTime.of(2024, 1, 1, 10, 0, 0, 0, ZoneOffset.UTC);

    private TestFixtures() {
    }

    /**
     * Spy validator that records whether it was invoked.
     * Use it to verify chain propagation: link it after the validator under test
     * and assert {@code wasCalled} is true once {@code validate()} returns normally.
     */
    public static class TrackingValidator extends QuoteValidator {
        public boolean wasCalled = false;

        @Override
        public void validate(QuoteValidationContext context) {
            wasCalled = true;
        }
    }

    public static Customer customer() {
        return new Customer(
                "36205578900",
                "John Wick",
                "NATURAL",
                "MALE",
                LocalDate.of(1973, 5, 2),
                "johnwick@gmail.com",
                11950503030L
        );
    }

    public static Product activeProduct() {
        return new Product(
                PRODUCT_ID,
                "Seguro de Vida",
                CREATED_AT,
                true,
                List.of(OFFER_ID)
        );
    }

    public static Product inactiveProduct() {
        return new Product(
                PRODUCT_ID,
                "Seguro de Vida",
                CREATED_AT,
                false,
                List.of(OFFER_ID)
        );
    }

    public static Offer activeOffer() {
        return new Offer(
                OFFER_ID,
                PRODUCT_ID,
                "Oferta Especial",
                CREATED_AT,
                true,
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("600000")
                ),
                List.of("24h Locksmith", "Electrical assistance"),
                new MonthlyPremiumAmount(
                        new BigDecimal("200"),
                        new BigDecimal("50"),
                        new BigDecimal("100")
                )
        );
    }

    public static Offer inactiveOffer() {
        return new Offer(
                OFFER_ID,
                PRODUCT_ID,
                "Oferta Especial",
                CREATED_AT,
                false,
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("600000")
                ),
                List.of("24h Locksmith", "Electrical assistance"),
                new MonthlyPremiumAmount(
                        new BigDecimal("200"),
                        new BigDecimal("50"),
                        new BigDecimal("100")
                )
        );
    }

    public static InsuranceQuote validQuote() {
        return new InsuranceQuote(
                PRODUCT_ID,
                OFFER_ID,
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                customer()
        );
    }

    public static InsuranceQuoteEvent quoteEvent() {
        return new InsuranceQuoteEvent(
                QUOTE_ID,
                PRODUCT_ID.toString(),
                OFFER_ID.toString(),
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith")
        );
    }

    public static InsuranceQuoteResult quoteResult() {
        return new InsuranceQuoteResult(
                QUOTE_ID,
                PRODUCT_ID.toString(),
                OFFER_ID.toString(),
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                customer(),
                null,
                null,
                LocalDateTime.of(2024, 1, 1, 10, 0, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0, 0)
        );
    }

    public static PolicyIssuedEvent policyIssuedEvent() {
        return new PolicyIssuedEvent(
                "POL-001",
                QUOTE_ID,
                LocalDateTime.of(2024, 6, 1, 13, 30, 0)
        );
    }

    public static ProductResponse productResponse() {
        return new ProductResponse(
                PRODUCT_ID,
                "Seguro de Vida",
                CREATED_AT,
                true,
                List.of(OFFER_ID)
        );
    }

    public static OfferResponse offerResponse() {
        return new OfferResponse(
                OFFER_ID,
                PRODUCT_ID,
                "Oferta Especial",
                CREATED_AT,
                true,
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("600000")
                ),
                List.of("24h Locksmith", "Electrical assistance"),
                new MonthlyPremiumAmountResponse(
                        new BigDecimal("200"),
                        new BigDecimal("50"),
                        new BigDecimal("100")
                )
        );
    }

    public static InsuranceQuoteDocument quoteDocument() {
        return new InsuranceQuoteDocument(
                QUOTE_ID,
                PRODUCT_ID.toString(),
                OFFER_ID.toString(),
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                new CustomerDocument(
                        "36205578900",
                        "John Wick",
                        "NATURAL",
                        "MALE",
                        LocalDate.of(1973, 5, 2),
                        "johnwick@gmail.com",
                        11950503030L
                ),
                null,
                null,
                LocalDateTime.of(2024, 1, 1, 10, 0, 0),
                LocalDateTime.of(2024, 1, 1, 10, 0, 0)
        );
    }

    public static String validInsuranceQuoteRequestJson() {
        return """
                {
                    "product_id": "1b2da7cc-b367-4196-8a78-9cfeec21f587",
                    "offer_id": "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56",
                    "category": "HOME",
                    "total_monthly_premium_amount": 100,
                    "total_coverage_amount": 600000,
                    "coverages": {
                        "Fire": 500000,
                        "Natural disasters": 100000
                    },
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
                """;
    }

}
