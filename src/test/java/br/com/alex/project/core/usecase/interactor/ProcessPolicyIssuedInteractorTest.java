package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.PolicyIssuedEvent;
import br.com.alex.project.core.usecase.gateway.UpdateInsurancePolicyGateway;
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

import java.time.LocalDateTime;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessPolicyIssuedInteractor")
class ProcessPolicyIssuedInteractorTest {

    @Mock
    private UpdateInsurancePolicyGateway updateInsurancePolicyGateway;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @InjectMocks
    private ProcessPolicyIssuedInteractor interactor;

    @Test
    void givenPolicyIssuedEvent_whenProcess_thenQuoteIsUpdated() {
        PolicyIssuedEvent event = TestFixtures.policyIssuedEvent();

        interactor.execute(event);

        verify(updateInsurancePolicyGateway).update(
                TestFixtures.QUOTE_ID,
                "POL-001",
                LocalDateTime.of(2024, 6, 1, 13, 30, 0)
        );
    }

}
