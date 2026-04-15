package br.com.alex.project.core.usecase.gateway;

import br.com.alex.project.core.domain.InsuranceQuoteEvent;

public interface InsuranceQuoteEventGateway {

    void publish(InsuranceQuoteEvent event);

}
