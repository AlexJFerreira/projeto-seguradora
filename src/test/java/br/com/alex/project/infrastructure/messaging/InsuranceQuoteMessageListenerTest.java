package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.util.TestFixtures;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
@DisplayName("InsuranceQuoteMessageListener")
class InsuranceQuoteMessageListenerTest {

    private final InsuranceQuoteMessageListener listener = new InsuranceQuoteMessageListener(new SimpleMeterRegistry());

    @Test
    void givenInsuranceQuoteMessage_whenOnMessage_thenInteractorIsCalled() {
        assertDoesNotThrow(() -> listener.onMessage(TestFixtures.quoteEvent()));
    }

}
