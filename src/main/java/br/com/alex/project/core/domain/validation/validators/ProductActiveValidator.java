package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;

public class ProductActiveValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        context.product().validateIsActive();
        validateNext(context);
    }

}
