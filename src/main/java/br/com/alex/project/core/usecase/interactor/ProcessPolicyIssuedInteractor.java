package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.usecase.gateway.UpdateInsurancePolicyGateway;
import br.com.alex.project.core.domain.PolicyIssuedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProcessPolicyIssuedInteractor implements ProcessPolicyIssuedUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPolicyIssuedInteractor.class);

    private final UpdateInsurancePolicyGateway updateInsurancePolicyGateway;

    public ProcessPolicyIssuedInteractor(UpdateInsurancePolicyGateway updateInsurancePolicyGateway) {
        this.updateInsurancePolicyGateway = updateInsurancePolicyGateway;
    }

    @Override
    public void execute(PolicyIssuedEvent event) {
        log.info("Processing policy: policyId={}, quoteId={}", event.policyId(), event.quoteId());
        updateInsurancePolicyGateway.update(event.quoteId(), event.policyId(), event.issuedAt());
        log.info("Quote {} updated with policy {}", event.quoteId(), event.policyId());
    }

}
