package br.com.alex.project.infrastructure.messaging;

import br.com.alex.project.core.domain.PolicyIssuedEvent;
import br.com.alex.project.core.usecase.interactor.ProcessPolicyIssuedUseCase;
import br.com.alex.project.util.TestFixtures;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PolicyIssuedMessageListener")
class PolicyIssuedMessageListenerTest {

    @Mock
    private ProcessPolicyIssuedUseCase processPolicyIssuedUseCase;

    @Mock
    private ObjectMapper objectMapper;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private PolicyIssuedMessageListener listener;

    @Test
    void givenValidJson_whenOnMessage_thenInteractorIsCalled() throws Exception {
        String payload = "{\"policyId\":\"POL-001\",\"quoteId\":1,\"issuedAt\":\"2024-06-01T13:30:00\"}";
        when(objectMapper.readValue(anyString(), eq(PolicyIssuedEvent.class)))
                .thenReturn(TestFixtures.policyIssuedEvent());

        listener.onMessage(payload);

        verify(processPolicyIssuedUseCase).execute(TestFixtures.policyIssuedEvent());
    }

    @Test
    void givenInvalidJson_whenOnMessage_thenInteractorIsNotCalled() throws Exception {
        when(objectMapper.readValue(anyString(), eq(PolicyIssuedEvent.class)))
                .thenThrow(new JsonProcessingException("bad") {});

        assertDoesNotThrow(() -> listener.onMessage("invalid"));

        verify(processPolicyIssuedUseCase, never()).execute(TestFixtures.policyIssuedEvent());
    }

}
