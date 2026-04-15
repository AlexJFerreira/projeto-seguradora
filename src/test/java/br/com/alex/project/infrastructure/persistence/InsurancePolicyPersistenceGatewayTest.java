package br.com.alex.project.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("InsurancePolicyPersistenceGateway")
class InsurancePolicyPersistenceGatewayTest {

    @Mock
    private InsuranceQuoteRepository repository;

    @InjectMocks
    private InsurancePolicyPersistenceGateway adapter;

    @Test
    void givenPolicyIssuedEvent_whenUpdate_thenQuoteIsUpdated() {
        adapter.update(1L, "POL-001", LocalDateTime.of(2024, 6, 1, 13, 30, 0));

        verify(repository).updatePolicyFields(eq(1L), eq("POL-001"), eq("2024-06-01T13:30:00"), anyString());
    }

}
