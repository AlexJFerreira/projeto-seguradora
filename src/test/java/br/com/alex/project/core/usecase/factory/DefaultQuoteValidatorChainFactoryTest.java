package br.com.alex.project.core.usecase.factory;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("DefaultQuoteValidatorChainFactory")
class DefaultQuoteValidatorChainFactoryTest {

    private final QuoteValidatorChainFactory factory = new DefaultQuoteValidatorChainFactory();

    @Test
    void givenValidContext_whenBuildAndValidate_thenNoExceptionIsThrown() {
        QuoteValidator chain = factory.build();
        QuoteValidationContext context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> chain.validate(context));
    }

    @Test
    void givenInactiveProduct_whenBuildAndValidate_thenThrowsException() {
        QuoteValidator chain = factory.build();
        QuoteValidationContext context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.inactiveProduct(),
                TestFixtures.activeOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> chain.validate(context));
        assertTrue(exception.getMessage().contains("Inactive product"));
    }

    @Test
    void givenInactiveOffer_whenBuildAndValidate_thenThrowsException() {
        QuoteValidator chain = factory.build();
        QuoteValidationContext context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.inactiveOffer()
        );

        var exception = assertThrows(QuoteValidationException.class, () -> chain.validate(context));
        assertTrue(exception.getMessage().contains("Inactive offer"));
    }

    @Test
    void givenEachCallToBuild_whenValidate_thenReturnsIndependentChain() {
        QuoteValidator chain1 = factory.build();
        QuoteValidator chain2 = factory.build();

        QuoteValidationContext context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> chain1.validate(context));
        assertDoesNotThrow(() -> chain2.validate(context));
    }

}
