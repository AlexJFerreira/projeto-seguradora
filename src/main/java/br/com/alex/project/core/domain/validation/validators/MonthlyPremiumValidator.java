package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.MonthlyPremiumAmount;
import br.com.alex.project.core.domain.exception.QuoteValidationException;

import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import java.math.BigDecimal;

public class MonthlyPremiumValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        final BigDecimal premium = context.quote().totalMonthlyPremiumAmount();
        final MonthlyPremiumAmount limits = context.offer().monthlyPremiumAmount();

        if (premium.compareTo(limits.minAmount()) < 0 || premium.compareTo(limits.maxAmount()) > 0) {
            throw new QuoteValidationException("Monthly premium " + premium + " is out of the allowed range [" + limits.minAmount() + ", " + limits.maxAmount() + "]");
        }

        validateNext(context);
    }

}
