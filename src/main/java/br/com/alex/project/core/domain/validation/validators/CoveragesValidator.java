package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.exception.QuoteValidationException;

import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import java.math.BigDecimal;
import java.util.Map;

public class CoveragesValidator extends QuoteValidator {

    @Override
    public void validate(QuoteValidationContext context) {
        final Map<String, BigDecimal> offerCoverages = context.offer().coverages();
        final Map<String, BigDecimal> quoteCoverages = context.quote().coverages();

        for (Map.Entry<String, BigDecimal> entry : quoteCoverages.entrySet()) {
            String coverage = entry.getKey();
            BigDecimal amount = entry.getValue();

            if (!offerCoverages.containsKey(coverage)) {
                throw new QuoteValidationException("Coverage not available in offer: " + coverage);
            }

            if (amount.compareTo(offerCoverages.get(coverage)) > 0) {
                throw new QuoteValidationException("Coverage '" + coverage + "' amount exceeds the maximum allowed value of " + offerCoverages.get(coverage));
            }
        }
        validateNext(context);
    }

}
