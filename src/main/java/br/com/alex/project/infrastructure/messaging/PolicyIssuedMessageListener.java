package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.core.usecase.interactor.ProcessPolicyIssuedUseCase;
import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.core.domain.PolicyIssuedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class PolicyIssuedMessageListener {

    private static final Logger log = LoggerFactory.getLogger(PolicyIssuedMessageListener.class);

    private final ProcessPolicyIssuedUseCase processPolicyIssuedUseCase;
    private final ObjectMapper objectMapper;

    public PolicyIssuedMessageListener(ProcessPolicyIssuedUseCase processPolicyIssuedUseCase,
                                       ObjectMapper objectMapper) {
        this.processPolicyIssuedUseCase = processPolicyIssuedUseCase;
        this.objectMapper = objectMapper;
    }

    @JmsListener(destination = JmsConfig.QUEUE_INSURANCE_POLICIES, containerFactory = "policiesContainerFactory")
    public void onMessage(String payload) {
        try {
            PolicyIssuedEvent event = objectMapper.readValue(payload, PolicyIssuedEvent.class);
            log.info("Message received from queue '{}': policyId={}, quoteId={}, issuedAt={}",
                    JmsConfig.QUEUE_INSURANCE_POLICIES,
                    event.policyId(),
                    event.quoteId(),
                    event.issuedAt());

            processPolicyIssuedUseCase.execute(event);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize message from queue '{}': payload={}", JmsConfig.QUEUE_INSURANCE_POLICIES, payload, e);
        }
    }

}
