package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class InsuranceQuoteMessagingGateway implements InsuranceQuoteEventGateway {

    private final JmsTemplate jmsTemplate;

    public InsuranceQuoteMessagingGateway(JmsTemplate jmsTemplate) {
        this.jmsTemplate = jmsTemplate;
    }

    @Override
    public void publish(InsuranceQuoteEvent event) {
        jmsTemplate.convertAndSend(JmsConfig.QUEUE_INSURANCE_QUOTES, event);
    }

}
