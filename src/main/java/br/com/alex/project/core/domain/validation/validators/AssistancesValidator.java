package br.com.alex.project.core.domain.validation.validators;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import java.util.List;

public class AssistancesValidator extends QuoteValidator {

  @Override
  public void validate(QuoteValidationContext context) {
    final List<String> offerAssistances = context.offer().assistances();

    context.quote().assistances()
        .stream()
        .filter(assistance -> !offerAssistances.contains(assistance))
        .findFirst()
        .ifPresent(assistance -> {
          throw new QuoteValidationException("Assistance not available in offer: " + assistance);
        });

    validateNext(context);
  }

}
