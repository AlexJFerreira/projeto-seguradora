package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class InsuranceQuoteMessagingGateway implements InsuranceQuoteEventGateway {

    private final JmsTemplate jmsTemplate;
    private final Counter publishedCounter;

    public InsuranceQuoteMessagingGateway(JmsTemplate jmsTemplate, MeterRegistry meterRegistry) {
        this.jmsTemplate = jmsTemplate;
        this.publishedCounter = Counter.builder("insurance.quote.event.published")
                .description("Quote events published to the JMS queue")
                .register(meterRegistry);
    }

    @Override
    public void publish(InsuranceQuoteEvent event) {
        jmsTemplate.convertAndSend(JmsConfig.QUEUE_INSURANCE_QUOTES, event);
        publishedCounter.increment();
    }

}
