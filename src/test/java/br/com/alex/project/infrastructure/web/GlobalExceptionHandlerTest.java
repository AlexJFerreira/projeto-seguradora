package br.com.alex.project.infrastructure.web;

import br.com.alex.project.core.domain.exception.QuoteValidationException;
import br.com.alex.project.infrastructure.web.dto.ErrorResponse;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler(new SimpleMeterRegistry());

    @Test
    void givenQuoteValidationException_whenHandled_thenReturns422() {
        QuoteValidationException ex = new QuoteValidationException("Inactive product: some-id");

        ResponseEntity<ErrorResponse> response = handler.handleQuoteValidationException(ex);

        assertEquals(422, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(422, response.getBody().status());
        assertEquals("Inactive product: some-id", response.getBody().message());
    }

    @Test
    void givenConstraintViolationException_whenHandled_thenReturns400() {
        @SuppressWarnings("unchecked")
        ConstraintViolation<Object> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(path.toString()).thenReturn("id");
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("must be positive");

        ConstraintViolationException ex = new ConstraintViolationException(Set.of(violation));

        ResponseEntity<ErrorResponse> response = handler.handleConstraintViolationException(ex);

        assertEquals(400, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().status());
        assertEquals("id: must be positive", response.getBody().message());
    }

    @Test
    void givenFeignNotFoundException_whenHandled_thenReturns422() {
        FeignException.NotFound ex = mock(FeignException.NotFound.class);

        ResponseEntity<ErrorResponse> response = handler.handleFeignNotFoundException(ex);

        assertEquals(422, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(422, response.getBody().status());
        assertEquals("Referenced product or offer not found", response.getBody().message());
    }

    @Test
    void givenCallNotPermittedException_whenHandled_thenReturns503() {
        CallNotPermittedException ex = mock(CallNotPermittedException.class);

        ResponseEntity<ErrorResponse> response = handler.handleCallNotPermittedException(ex);

        assertEquals(503, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(503, response.getBody().status());
        assertEquals("External service temporarily unavailable", response.getBody().message());
    }

}
