package br.com.alex.project.infrastructure.client;

import br.com.alex.project.core.domain.Offer;
import br.com.alex.project.util.TestFixtures;
import feign.FeignException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("OfferHttpGateway")
class OfferHttpGatewayTest {

    @Mock
    private OfferClient offerClient;

    @InjectMocks
    private OfferHttpGateway gateway;

    @Test
    void givenExistingOffer_whenFindById_thenReturnsOffer() {
        when(offerClient.findById(TestFixtures.OFFER_ID)).thenReturn(TestFixtures.offerResponse());

        Optional<Offer> result = gateway.findById(TestFixtures.OFFER_ID);

        assertTrue(result.isPresent());
        Offer offer = result.get();
        assertEquals(TestFixtures.OFFER_ID, offer.id());
        assertEquals(TestFixtures.PRODUCT_ID, offer.productId());
        assertTrue(offer.active());
        assertEquals(TestFixtures.offerResponse().coverages(), offer.coverages());
        assertEquals(new BigDecimal("200"), offer.monthlyPremiumAmount().maxAmount());
        assertEquals(new BigDecimal("50"), offer.monthlyPremiumAmount().minAmount());
        assertEquals(new BigDecimal("100"), offer.monthlyPremiumAmount().suggestedAmount());
    }

    @Test
    void givenNonExistingId_whenFindById_thenReturnsEmpty() {
        when(offerClient.findById(any())).thenThrow(mock(FeignException.NotFound.class));

        Optional<Offer> result = gateway.findById(TestFixtures.OFFER_ID);

        assertTrue(result.isEmpty());
    }

}
