package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("OfferActiveValidator")
class OfferActiveValidatorTest {

    private final OfferActiveValidator validator = new OfferActiveValidator();

    @Test
    void givenActiveOffer_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenInactiveOffer_whenValidate_thenThrowsException() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.inactiveOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("Inactive offer"));
        assertTrue(exception.getMessage().contains(TestFixtures.OFFER_ID.toString()));
    }

    @Test
    void givenActiveOffer_whenValidate_thenCallsNextValidator() {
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
