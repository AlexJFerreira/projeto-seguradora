package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;

public class OfferBelongsToProductValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        context.product().validateContainsOffer(context.offer().id());
        validateNext(context);
    }

}
