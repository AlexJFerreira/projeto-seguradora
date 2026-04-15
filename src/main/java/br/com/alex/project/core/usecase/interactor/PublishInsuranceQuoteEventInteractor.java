package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import org.springframework.stereotype.Service;

@Service
public class PublishInsuranceQuoteEventInteractor implements PublishInsuranceQuoteEventUseCase {

    private final InsuranceQuoteEventGateway eventGateway;

    public PublishInsuranceQuoteEventInteractor(InsuranceQuoteEventGateway eventGateway) {
        this.eventGateway = eventGateway;
    }

    @Override
    public void execute(InsuranceQuoteEvent event) {
        eventGateway.publish(event);
    }

}
