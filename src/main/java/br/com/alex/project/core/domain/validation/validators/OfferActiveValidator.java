package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;

public class OfferActiveValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        context.offer().validateIsActive();
        validateNext(context);
    }

}
