package br.com.alex.project.core.usecase.interactor;

import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("PublishInsuranceQuoteEventInteractor")
class PublishInsuranceQuoteEventInteractorTest {

    @Mock
    private InsuranceQuoteEventGateway eventGateway;

    @InjectMocks
    private PublishInsuranceQuoteEventInteractor interactor;

    @Test
    void givenInsuranceQuote_whenPublish_thenEventIsPublished() {
        InsuranceQuoteEvent event = TestFixtures.quoteEvent();

        interactor.execute(event);

        verify(eventGateway).publish(event);
    }

}
