package br.com.alex.project.core.usecase.factory;

import br.com.alex.project.core.domain.validation.QuoteValidator;

public interface QuoteValidatorChainFactory {
    QuoteValidator build();
}
