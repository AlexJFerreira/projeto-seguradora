package br.com.alex.project.core.domain.validation;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("QuoteValidator Chain")
class QuoteValidatorChainTest {

    @Test
    void givenValidatorChain_whenFirstValidatorFails_thenChainStops() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        FailingValidator failing = new FailingValidator();
        CountingValidator counting = new CountingValidator();
        failing.linkWith(counting);

        assertThrows(QuoteValidationException.class, () -> failing.validate(context));
        assertFalse(counting.wasCalled, "Next validator should not be called when previous one throws");
    }

    private static class FailingValidator extends QuoteValidator {
        @Override
        public void validate(QuoteValidationContext context) {
            throw new QuoteValidationException("Validation failed");
        }
    }

    private static class CountingValidator extends QuoteValidator {
        boolean wasCalled = false;

        @Override
        public void validate(QuoteValidationContext context) {
            wasCalled = true;
        }
    }

}
