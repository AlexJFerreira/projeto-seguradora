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

@DisplayName("AssistancesValidator")
class AssistancesValidatorTest {

    private final AssistancesValidator validator = new AssistancesValidator();

    @Test
    void givenAssistancesInOffer_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenAssistanceNotInOffer_whenValidate_thenThrowsException() {
        InsuranceQuote quoteWithInvalidAssistance = new InsuranceQuote(
                TestFixtures.PRODUCT_ID,
                TestFixtures.OFFER_ID,
                "HOME",
                new BigDecimal("100"),
                new BigDecimal("600000"),
                Map.of(
                        "Fire", new BigDecimal("500000"),
                        "Natural disasters", new BigDecimal("100000")
                ),
                List.of("Pet care"),
                TestFixtures.customer()
        );
        var context = new QuoteValidationContext(
                quoteWithInvalidAssistance,
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("Assistance not available in offer"));
        assertTrue(exception.getMessage().contains("Pet care"));
    }

    @Test
    void givenAssistancesInOffer_whenValidate_thenCallsNextValidator() {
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
