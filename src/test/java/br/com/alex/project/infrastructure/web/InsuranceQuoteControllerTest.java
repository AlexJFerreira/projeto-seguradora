package br.com.alex.project.infrastructure.web;

import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.usecase.interactor.CreateInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.GetInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.PublishInsuranceQuoteEventUseCase;
import br.com.alex.project.util.TestFixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("InsuranceQuoteController")
class InsuranceQuoteControllerTest {

    @Mock
    private CreateInsuranceQuoteUseCase createUseCase;

    @Mock
    private GetInsuranceQuoteUseCase getUseCase;

    @Mock
    private PublishInsuranceQuoteEventUseCase publishUseCase;

    @Captor
    private ArgumentCaptor<InsuranceQuote> quoteCaptor;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        InsuranceQuoteController controller = new InsuranceQuoteController(createUseCase, publishUseCase, getUseCase);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(new SimpleMeterRegistry()))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();
    }

    @Test
    void givenValidRequest_whenCreateQuote_thenReturns201() throws Exception {
        doNothing().when(createUseCase).execute(any(InsuranceQuote.class));

        mockMvc.perform(post("/insurance-quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestFixtures.validInsuranceQuoteRequestJson()))
                .andExpect(status().isCreated());

        verify(createUseCase).execute(quoteCaptor.capture());
        InsuranceQuote captured = quoteCaptor.getValue();
        assertEquals(TestFixtures.PRODUCT_ID, captured.productId());
        assertEquals(TestFixtures.OFFER_ID, captured.offerId());
        assertEquals("HOME", captured.category());
        assertEquals("John Wick", captured.customer().name());
    }

    @Test
    void givenMissingProductId_whenCreateQuote_thenReturns400() throws Exception {
        String jsonWithoutProductId = """
                {
                    "offer_id": "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56",
                    "abc": "HOME",
                    "total_monthly_premium_amount": 100,
                    "total_coverage_amount": 600000,
                    "coverages": {
                        "Fire": 500000
                    },
                    "assistances": ["24h Locksmith"],
                    "customer": {
                        "document_number": "36205578900",
                        "name": "John Wick",
                        "type": "NATURAL",
                        "gender": "MALE",
                        "date_of_birth": "1973-05-02",
                        "email": "johnwick@gmail.com",
                        "phone_number": 11950503030
                    }
                }
                """;

        mockMvc.perform(post("/insurance-quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonWithoutProductId))
                .andExpect(status().isBadRequest());
    }

    @Test
    void givenExistingId_whenGetQuote_thenReturns200() throws Exception {
        when(getUseCase.execute(1L)).thenReturn(Optional.of(TestFixtures.quoteResult()));

        mockMvc.perform(get("/insurance-quotes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.product_id").value(TestFixtures.PRODUCT_ID.toString()))
                .andExpect(jsonPath("$.category").value("HOME"));
    }

    @Test
    void givenNonExistingId_whenGetQuote_thenReturns404() throws Exception {
        when(getUseCase.execute(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/insurance-quotes/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void givenValidEvent_whenPublishEvent_thenReturns202() throws Exception {
        doNothing().when(publishUseCase).execute(any(InsuranceQuoteEvent.class));

        String eventJson = """
                {
                    "id": 1,
                    "productId": "%s",
                    "offerId": "%s",
                    "category": "HOME",
                    "totalMonthlyPremiumAmount": 100,
                    "totalCoverageAmount": 600000,
                    "coverages": {"Fire": 500000},
                    "assistances": ["24h Locksmith"]
                }
                """.formatted(TestFixtures.PRODUCT_ID, TestFixtures.OFFER_ID);

        mockMvc.perform(post("/insurance-quotes/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(eventJson))
                .andExpect(status().isAccepted());

        verify(publishUseCase).execute(any(InsuranceQuoteEvent.class));
    }

}
