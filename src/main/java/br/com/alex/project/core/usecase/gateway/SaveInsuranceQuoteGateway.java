package br.com.alex.project.core.usecase.gateway;

import br.com.alex.project.core.domain.InsuranceQuote;

public interface SaveInsuranceQuoteGateway {

    Long save(InsuranceQuote quote);

}
