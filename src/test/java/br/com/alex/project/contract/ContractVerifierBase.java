package br.com.alex.project.contract;

import br.com.alex.project.core.usecase.interactor.CreateInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.GetInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.PublishInsuranceQuoteEventUseCase;
import br.com.alex.project.infrastructure.web.GlobalExceptionHandler;
import br.com.alex.project.infrastructure.web.InsuranceQuoteController;
import br.com.alex.project.util.TestFixtures;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public abstract class ContractVerifierBase {

    @BeforeEach
    void setUp() {
        CreateInsuranceQuoteUseCase createUseCase = mock(CreateInsuranceQuoteUseCase.class);
        GetInsuranceQuoteUseCase getUseCase = mock(GetInsuranceQuoteUseCase.class);
        PublishInsuranceQuoteEventUseCase publishUseCase = mock(PublishInsuranceQuoteEventUseCase.class);

        when(getUseCase.execute(1L)).thenReturn(Optional.of(TestFixtures.quoteResult()));

        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        var controller = new InsuranceQuoteController(createUseCase, publishUseCase, getUseCase);

        var mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(new SimpleMeterRegistry()))
                .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
                .build();

        RestAssuredMockMvc.mockMvc(mockMvc);
    }
}
