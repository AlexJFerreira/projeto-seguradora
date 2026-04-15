package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import java.math.BigDecimal;

public class TotalCoverageAmountValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        BigDecimal sum = context.quote().coverages()
            .values()
            .stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (sum.compareTo(context.quote().totalCoverageAmount()) != 0) {
            throw new QuoteValidationException("Declared total coverage amount (" + context.quote().totalCoverageAmount() + ") does not match the sum of coverages (" + sum + ")");
        }

        validateNext(context);
    }

}
