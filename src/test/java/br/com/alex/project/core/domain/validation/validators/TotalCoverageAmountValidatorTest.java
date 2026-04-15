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

@DisplayName("TotalCoverageAmountValidator")
class TotalCoverageAmountValidatorTest {

    private final TotalCoverageAmountValidator validator = new TotalCoverageAmountValidator();

    @Test
    void givenTotalCoverageMatchingSum_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenTotalCoverageNotMatchingSum_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithWrongTotal = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("999999"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("24h Locksmith"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithWrongTotal,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("does not match the sum of coverages"));
    }

    @Test
    void givenTotalCoverageMatchingSum_whenValidate_thenCallsNextValidator() {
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
