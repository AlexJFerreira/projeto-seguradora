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

@DisplayName("CoveragesValidator")
class CoveragesValidatorTest {

    private final CoveragesValidator validator = new CoveragesValidator();

    @Test
    void givenValidCoveragesWithinLimits_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenCoverageKeyNotInOffer_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithInvalidCoverage = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("500000"),
                Map.of("Theft", new BigDecimal("500000")),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithInvalidCoverage,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("Coverage not available in offer"));
        assertTrue(exception.getMessage().contains("Theft"));
    }

    @Test
    void givenCoverageAmountExceedingLimit_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithExcessAmount = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("999999"),
                Map.of("Fire", new BigDecimal("999999")),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithExcessAmount,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("exceeds the maximum allowed value"));
        assertTrue(exception.getMessage().contains("Fire"));
    }

    @Test
    void givenValidCoverages_whenValidate_thenCallsNextValidator() {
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
