package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ProductActiveValidator")
class ProductActiveValidatorTest {

    private final ProductActiveValidator validator = new ProductActiveValidator();

    @Test
    void givenActiveProduct_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenInactiveProduct_whenValidate_thenThrowsException() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.inactiveProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("Inactive product"));
        assertTrue(exception.getMessage().contains(TestFixtures.PRODUCT_ID.toString()));
    }

    @Test
    void givenActiveProduct_whenValidate_thenCallsNextValidator() {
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
