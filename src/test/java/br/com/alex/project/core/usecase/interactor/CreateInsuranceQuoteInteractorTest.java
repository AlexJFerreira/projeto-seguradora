package br.com.alex.project.core.usecase.interactor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.core.domain.validation.QuoteValidationContext;
import br.com.alex.project.core.domain.validation.QuoteValidator;
import br.com.alex.project.core.usecase.factory.QuoteValidatorChainFactory;
import br.com.alex.project.core.usecase.gateway.InsuranceQuoteEventGateway;
import br.com.alex.project.core.usecase.gateway.OfferGateway;
import br.com.alex.project.core.usecase.gateway.ProductGateway;
import br.com.alex.project.core.usecase.gateway.SaveInsuranceQuoteGateway;
import br.com.alex.project.util.TestFixtures;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateInsuranceQuoteInteractor")
class CreateInsuranceQuoteInteractorTest {

  @Mock
  private ProductGateway productGateway;

  @Mock
  private OfferGateway offerGateway;

  @Mock
  private SaveInsuranceQuoteGateway saveInsuranceQuoteGateway;

  @Mock
  private InsuranceQuoteEventGateway eventGateway;

  @Mock
  private QuoteValidatorChainFactory chainFactory;

  @Spy
  private MeterRegistry meterRegistry = new SimpleMeterRegistry();

  @InjectMocks
  private CreateInsuranceQuoteInteractor interactor;

  @Captor
  private ArgumentCaptor<InsuranceQuoteEvent> eventCaptor;

  @Test
  void givenValidInput_whenCreateQuote_thenQuoteIsSavedAndReturned() {
    InsuranceQuote quote = TestFixtures.validQuote();
    QuoteValidator passingChain = mock(QuoteValidator.class);

    when(productGateway.findById(TestFixtures.PRODUCT_ID)).thenReturn(Optional.of(TestFixtures.activeProduct()));
    when(offerGateway.findById(TestFixtures.OFFER_ID)).thenReturn(Optional.of(TestFixtures.activeOffer()));
    when(chainFactory.build()).thenReturn(passingChain);
    when(saveInsuranceQuoteGateway.save(any(InsuranceQuote.class))).thenReturn(1L);

    interactor.execute(quote);

    verify(saveInsuranceQuoteGateway).save(any(InsuranceQuote.class));
    verify(eventGateway).publish(eventCaptor.capture());

    InsuranceQuoteEvent event = eventCaptor.getValue();
    assertEquals(1L, event.id());
    assertEquals(TestFixtures.PRODUCT_ID.toString(), event.productId());
    assertEquals(TestFixtures.OFFER_ID.toString(), event.offerId());
    assertEquals("HOME", event.category());
  }

  @Test
  void givenProductNotFound_whenCreateQuote_thenThrowsException() {
    InsuranceQuote quote = TestFixtures.validQuote();
    when(productGateway.findById(TestFixtures.PRODUCT_ID)).thenReturn(Optional.empty());

    var exception = assertThrows(QuoteValidationException.class, () -> interactor.execute(quote));

    assertTrue(exception.getMessage().contains("Product not found"));
    verify(saveInsuranceQuoteGateway, never()).save(any());
  }

  @Test
  void givenOfferNotFound_whenCreateQuote_thenThrowsException() {
    InsuranceQuote quote = TestFixtures.validQuote();
    when(productGateway.findById(TestFixtures.PRODUCT_ID)).thenReturn(Optional.of(TestFixtures.activeProduct()));
    when(offerGateway.findById(TestFixtures.OFFER_ID)).thenReturn(Optional.empty());

    var exception = assertThrows(QuoteValidationException.class, () -> interactor.execute(quote));

    assertTrue(exception.getMessage().contains("Offer not found"));
    verify(saveInsuranceQuoteGateway, never()).save(any());
  }

  @Test
  void givenValidationError_whenCreateQuote_thenThrowsException() {
    InsuranceQuote quote = TestFixtures.validQuote();
    QuoteValidator failingChain = mock(QuoteValidator.class);
    doThrow(new QuoteValidationException("Inactive product: " + TestFixtures.PRODUCT_ID))
        .when(failingChain).validate(any(QuoteValidationContext.class));

    when(productGateway.findById(TestFixtures.PRODUCT_ID)).thenReturn(Optional.of(TestFixtures.activeProduct()));
    when(offerGateway.findById(TestFixtures.OFFER_ID)).thenReturn(Optional.of(TestFixtures.activeOffer()));
    when(chainFactory.build()).thenReturn(failingChain);

    var exception = assertThrows(QuoteValidationException.class, () -> interactor.execute(quote));

    assertTrue(exception.getMessage().contains("Inactive product"));
    verify(saveInsuranceQuoteGateway, never()).save(any());
  }

}
