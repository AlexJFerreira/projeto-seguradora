package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MonthlyPremiumValidator")
class MonthlyPremiumValidatorTest {

    private final MonthlyPremiumValidator validator = new MonthlyPremiumValidator();

    @Test
    void givenPremiumWithinRange_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenPremiumBelowMinimum_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithLowPremium = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("10"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithLowPremium,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("out of the allowed range"));
    }

    @Test
    void givenPremiumAboveMaximum_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithHighPremium = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("999"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithHighPremium,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("out of the allowed range"));
    }

    @Test
    void givenPremiumAtMinimumBoundary_whenValidate_thenPasses() {
        InsuranceQuote quoteAtMin = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("50"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteAtMin,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenPremiumAtMaximumBoundary_whenValidate_thenPasses() {
        InsuranceQuote quoteAtMax = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("200"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteAtMax,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenPremiumWithinRange_whenValidate_thenCallsNextValidator() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );
        var tracking = new TestFixtures.TrackingValidator();
        validator.linkWith(tracking);

        validator.validate(context);

        assertTrue(tracking.wasCalled, "Next validator in chain should have been called");
    }

}
