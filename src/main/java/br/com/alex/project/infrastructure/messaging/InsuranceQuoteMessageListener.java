package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

// For testing
@Component
public class InsuranceQuoteMessageListener {

    private static final Logger log = LoggerFactory.getLogger(InsuranceQuoteMessageListener.class);

    private final Counter consumedCounter;

    public InsuranceQuoteMessageListener(MeterRegistry meterRegistry) {
        this.consumedCounter = Counter.builder("insurance.quote.event.consumed")
                .description("Quote events consumed from the JMS queue")
                .register(meterRegistry);
    }

    @JmsListener(destination = JmsConfig.QUEUE_INSURANCE_QUOTES)
    public void onMessage(InsuranceQuoteEvent event) {
        log.info("Message received from queue '{}': id={}, product={}, offer={}, category={}",
                JmsConfig.QUEUE_INSURANCE_QUOTES,
                event.id(),
                event.productId(),
                event.offerId(),
                event.category());
        consumedCounter.increment();
    }

}
