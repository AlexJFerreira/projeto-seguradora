package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.InsuranceQuoteResult;
import br.com.alex.project.core.usecase.gateway.FindInsuranceQuoteGateway;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetInsuranceQuoteInteractor")
class GetInsuranceQuoteInteractorTest {

    @Mock
    private FindInsuranceQuoteGateway findInsuranceQuoteGateway;

    @InjectMocks
    private GetInsuranceQuoteInteractor interactor;

    @Test
    void givenExistingQuote_whenGetQuote_thenReturnsQuote() {
        when(findInsuranceQuoteGateway.findById(1L)).thenReturn(Optional.of(TestFixtures.quoteResult()));

        Optional<InsuranceQuoteResult> result = interactor.execute(1L);

        assertTrue(result.isPresent());
        assertEquals(TestFixtures.QUOTE_ID, result.get().id());
    }

    @Test
    void givenNonExistingId_whenGetQuote_thenReturnsEmpty() {
        when(findInsuranceQuoteGateway.findById(999L)).thenReturn(Optional.empty());

        Optional<InsuranceQuoteResult> result = interactor.execute(999L);

        assertTrue(result.isEmpty());
    }

}
