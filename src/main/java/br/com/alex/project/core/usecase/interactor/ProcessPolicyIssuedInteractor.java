package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.usecase.gateway.UpdateInsurancePolicyGateway;
import br.com.alex.project.core.domain.PolicyIssuedEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProcessPolicyIssuedInteractor implements ProcessPolicyIssuedUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProcessPolicyIssuedInteractor.class);

    private final UpdateInsurancePolicyGateway updateInsurancePolicyGateway;
    private final Counter processedCounter;

    public ProcessPolicyIssuedInteractor(UpdateInsurancePolicyGateway updateInsurancePolicyGateway,
                                         MeterRegistry meterRegistry) {
        this.updateInsurancePolicyGateway = updateInsurancePolicyGateway;
        this.processedCounter = Counter.builder("insurance.policy.processed")
                .description("Insurance policies successfully linked to a quote")
                .register(meterRegistry);
    }

    @Override
    public void execute(PolicyIssuedEvent event) {
        log.info("Processing policy: policyId={}, quoteId={}", event.policyId(), event.quoteId());
        updateInsurancePolicyGateway.update(event.quoteId(), event.policyId(), event.issuedAt());
        log.info("Quote {} updated with policy {}", event.quoteId(), event.policyId());
        processedCounter.increment();
    }

}
