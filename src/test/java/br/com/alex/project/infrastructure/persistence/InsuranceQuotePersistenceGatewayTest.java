package br.com.alex.project.infrastructure.persistence;

import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteResult;
import br.com.alex.project.infrastructure.persistence.document.InsuranceQuoteDocument;
import br.com.alex.project.util.TestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("InsuranceQuotePersistenceGateway")
class InsuranceQuotePersistenceGatewayTest {

    @Mock
    private InsuranceQuoteRepository repository;

    @Mock
    private SequenceGeneratorService sequenceGenerator;

    @InjectMocks
    private InsuranceQuotePersistenceGateway adapter;

    @Captor
    private ArgumentCaptor<InsuranceQuoteDocument> documentCaptor;

    @Test
    void givenInsuranceQuote_whenSave_thenDocumentIsPersisted() {
        when(sequenceGenerator.nextSequence("quotes")).thenReturn(1L);
        when(repository.save(any(InsuranceQuoteDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Long id = adapter.save(TestFixtures.validQuote());

        assertEquals(1L, id);
        verify(repository).save(documentCaptor.capture());
        InsuranceQuoteDocument savedDoc = documentCaptor.getValue();
        assertEquals(1L, savedDoc.id());
        assertEquals(TestFixtures.PRODUCT_ID.toString(), savedDoc.productId());
        assertEquals(TestFixtures.OFFER_ID.toString(), savedDoc.offerId());
        assertEquals("HOME", savedDoc.category());
    }

    @Test
    void givenExistingId_whenFindById_thenReturnsQuote() {
        when(repository.findById(1L)).thenReturn(Optional.of(TestFixtures.quoteDocument()));

        Optional<InsuranceQuoteResult> result = adapter.findById(1L);

        assertTrue(result.isPresent());
        InsuranceQuoteResult quoteResult = result.get();
        assertEquals(TestFixtures.QUOTE_ID, quoteResult.id());
        assertEquals(TestFixtures.PRODUCT_ID.toString(), quoteResult.productId());
        assertEquals(TestFixtures.OFFER_ID.toString(), quoteResult.offerId());
        assertEquals("HOME", quoteResult.category());
        assertEquals("John Wick", quoteResult.customer().name());
        assertEquals("johnwick@gmail.com", quoteResult.customer().email());
    }

    @Test
    void givenNonExistingId_whenFindById_thenReturnsEmpty() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        Optional<InsuranceQuoteResult> result = adapter.findById(999L);

        assertTrue(result.isEmpty());
    }

}
