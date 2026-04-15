package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.MonthlyPremiumAmount;
import br.com.alex.project.core.domain.Offer;
import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("OfferBelongsToProductValidator")
class OfferBelongsToProductValidatorTest {

    private final OfferBelongsToProductValidator validator = new OfferBelongsToProductValidator();

    @Test
    void givenOfferBelongingToProduct_whenValidate_thenPasses() {
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                TestFixtures.activeOffer()
        );

        assertDoesNotThrow(() -> validator.validate(context));
    }

    @Test
    void givenOfferNotBelongingToProduct_whenValidate_thenThrowsException() {
        UUID differentOfferId = UUID.randomUUID();
        Offer offerNotInProduct = new Offer(
                differentOfferId,
                TestFixtures.PRODUCT_ID,
                "Other Offer",
                OffsetDateTime.now(),
                true,
                Map.of("Fire", new BigDecimal("500000")),
                List.of("24h Locksmith"),
                new MonthlyPremiumAmount(new BigDecimal("200"), new BigDecimal("50"), new BigDecimal("100"))
        );
        var context = new QuoteValidationContext(
                TestFixtures.validQuote(),
                TestFixtures.activeProduct(),
                offerNotInProduct
        );

        var exception = assertThrows(QuoteValidationException.class, () -> validator.validate(context));
        assertTrue(exception.getMessage().contains("does not belong to product"));
        assertTrue(exception.getMessage().contains(differentOfferId.toString()));
        assertTrue(exception.getMessage().contains(TestFixtures.PRODUCT_ID.toString()));
    }

    @Test
    void givenOfferBelongingToProduct_whenValidate_thenCallsNextValidator() {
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
