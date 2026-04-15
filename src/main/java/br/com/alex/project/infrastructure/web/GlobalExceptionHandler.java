package br.com.alex.project.infrastructure.web;

import br.com.alex.project.infrastructure.web.dto.ErrorResponse;
import br.com.alex.project.core.domain.exception.QuoteValidationException;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(QuoteValidationException.class)
    public ResponseEntity<ErrorResponse> handleQuoteValidationException(QuoteValidationException ex) {
        log.warn("Invalid quote: {}", ex.getMessage());
        return ResponseEntity.status(422).body(new ErrorResponse(422, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        List<ErrorResponse.FieldError> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .toList();
        log.warn("Validation failed: {}", fields);
        return ResponseEntity.status(400).body(new ErrorResponse(400, "Validation failed for " + fields.size() + " field(s)", fields));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolationException(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(cv -> cv.getPropertyPath() + ": " + cv.getMessage())
                .collect(Collectors.joining(", "));
        log.warn("Invalid parameter: {}", message);
        return ResponseEntity.status(400).body(new ErrorResponse(400, message));
    }

    @ExceptionHandler(FeignException.NotFound.class)
    public ResponseEntity<ErrorResponse> handleFeignNotFoundException(FeignException.NotFound ex) {
        log.warn("External resource not found: {}", ex.getMessage());
        return ResponseEntity.status(422).body(new ErrorResponse(422, "Referenced product or offer not found"));
    }

    @ExceptionHandler(CallNotPermittedException.class)
    public ResponseEntity<ErrorResponse> handleCallNotPermittedException(CallNotPermittedException ex) {
        log.error("Circuit breaker open: {}", ex.getMessage());
        return ResponseEntity.status(503).body(new ErrorResponse(503, "External service temporarily unavailable"));
    }

}
