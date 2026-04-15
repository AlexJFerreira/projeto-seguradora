package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.InsuranceQuoteEvent;

public interface PublishInsuranceQuoteEventUseCase {

    void execute(InsuranceQuoteEvent event);

}
