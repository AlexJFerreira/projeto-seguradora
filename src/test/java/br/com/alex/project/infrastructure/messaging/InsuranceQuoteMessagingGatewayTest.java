package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.infrastructure.config.JmsConfig;
import br.com.alex.project.util.TestFixtures;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jms.core.JmsTemplate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("InsuranceQuoteMessagingGateway")
class InsuranceQuoteMessagingGatewayTest {

    @Mock
    private JmsTemplate jmsTemplate;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private InsuranceQuoteMessagingGateway adapter;

    @Test
    void givenInsuranceQuoteEvent_whenPublish_thenMessageIsSent() {
        adapter.publish(TestFixtures.quoteEvent());

        verify(jmsTemplate).convertAndSend(JmsConfig.QUEUE_INSURANCE_QUOTES, TestFixtures.quoteEvent());
    }

}
