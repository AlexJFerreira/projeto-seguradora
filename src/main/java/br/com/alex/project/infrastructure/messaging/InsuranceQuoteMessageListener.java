package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

// For testing
@Component
public class InsuranceQuoteMessageListener {

    private static final Logger log = LoggerFactory.getLogger(InsuranceQuoteMessageListener.class);

    @JmsListener(destination = JmsConfig.QUEUE_INSURANCE_QUOTES)
    public void onMessage(InsuranceQuoteEvent event) {
        log.info("Message received from queue '{}': id={}, product={}, offer={}, category={}",
                JmsConfig.QUEUE_INSURANCE_QUOTES,
                event.id(),
                event.productId(),
                event.offerId(),
                event.category());
    }

}
