package br.com.alex.project.infrastructure.persistence;

import br.com.alex.project.infrastructure.persistence.document.SequenceDocument;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.mongodb.core.MongoTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("SequenceGeneratorService")
class SequenceGeneratorServiceTest {

    @Mock
    private MongoTemplate mongoTemplate;

    @InjectMocks
    private SequenceGeneratorService sequenceGeneratorService;

    @Test
    void givenSequenceRequest_whenNextSequence_thenReturnsIncrementedValue() {
        SequenceDocument sequenceDocument = mock(SequenceDocument.class);
        when(sequenceDocument.getSeq()).thenReturn(42L);
        when(mongoTemplate.findAndModify(any(), any(), any(), eq(SequenceDocument.class)))
                .thenReturn(sequenceDocument);

        long result = sequenceGeneratorService.nextSequence("quotes");

        assertEquals(42L, result);
    }

}
