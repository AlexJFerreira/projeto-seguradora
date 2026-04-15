package br.com.alex.project.infrastructure.web;

import br.com.alex.project.core.domain.Customer;
import br.com.alex.project.core.domain.InsuranceQuote;
import br.com.alex.project.core.domain.InsuranceQuoteEvent;
import br.com.alex.project.core.domain.InsuranceQuoteResult;
import br.com.alex.project.core.usecase.interactor.CreateInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.GetInsuranceQuoteUseCase;
import br.com.alex.project.core.usecase.interactor.PublishInsuranceQuoteEventUseCase;
import br.com.alex.project.infrastructure.web.dto.CustomerResponse;
import br.com.alex.project.infrastructure.web.dto.ErrorResponse;
import br.com.alex.project.infrastructure.web.dto.InsuranceQuoteRequest;
import br.com.alex.project.infrastructure.web.dto.InsuranceQuoteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Insurance Quotes", description = "Insurance quote operations")
@Validated
@RestController
@RequestMapping("/insurance-quotes")
public class InsuranceQuoteController {

  private final CreateInsuranceQuoteUseCase createInsuranceQuoteUseCase;
  private final PublishInsuranceQuoteEventUseCase publishInsuranceQuoteEventUseCase;
  private final GetInsuranceQuoteUseCase getInsuranceQuoteUseCase;

  public InsuranceQuoteController(CreateInsuranceQuoteUseCase createInsuranceQuoteUseCase,
                                  PublishInsuranceQuoteEventUseCase publishInsuranceQuoteEventUseCase,
                                  GetInsuranceQuoteUseCase getInsuranceQuoteUseCase) {
    this.createInsuranceQuoteUseCase = createInsuranceQuoteUseCase;
    this.publishInsuranceQuoteEventUseCase = publishInsuranceQuoteEventUseCase;
    this.getInsuranceQuoteUseCase = getInsuranceQuoteUseCase;
  }

  @Operation(summary = "Create quote", description = "Validates, persists and publishes a new insurance quote")
  @ApiResponse(responseCode = "201", description = "Quote created successfully")
  @ApiResponse(responseCode = "400", description = "Invalid request parameters", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(responseCode = "422", description = "Business rule violation", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(responseCode = "503", description = "External service unavailable", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public void create(@Valid @RequestBody InsuranceQuoteRequest request) {
    createInsuranceQuoteUseCase.execute(toDomain(request));
  }

  @Operation(summary = "Get quote", description = "Returns the data of an insurance quote by ID")
  @ApiResponse(responseCode = "200", description = "Quote found")
  @ApiResponse(responseCode = "400", description = "Invalid ID", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(responseCode = "404", description = "Quote not found", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @ApiResponse(responseCode = "503", description = "External service unavailable", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  @GetMapping("/{id}")
  public ResponseEntity<InsuranceQuoteResponse> get(@Parameter(description = "Quote ID", example = "1") @Positive @PathVariable Long id) {
    return getInsuranceQuoteUseCase.execute(id)
        .map(this::toResponse)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }

  // For testing
  @Operation(summary = "Publish quote event", description = "Manually publishes an insurance quote event to the queue")
  @ApiResponse(responseCode = "202", description = "Evento aceito para processamento")
  @PostMapping("/events")
  @ResponseStatus(HttpStatus.ACCEPTED)
  public void publishEvent(@RequestBody InsuranceQuoteEvent event) {
    publishInsuranceQuoteEventUseCase.execute(event);
  }

  private InsuranceQuote toDomain(InsuranceQuoteRequest request) {
    Customer customer = new Customer(
        request.customer().documentNumber(),
        request.customer().name(),
        request.customer().type(),
        request.customer().gender(),
        request.customer().dateOfBirth(),
        request.customer().email(),
        request.customer().phoneNumber()
    );
    return new InsuranceQuote(
        request.productId(),
        request.offerId(),
        request.category(),
        request.totalMonthlyPremiumAmount(),
        request.totalCoverageAmount(),
        request.coverages(),
        request.assistances(),
        customer
    );
  }

  private InsuranceQuoteResponse toResponse(InsuranceQuoteResult result) {
    CustomerResponse customer = new CustomerResponse(
        result.customer().documentNumber(),
        result.customer().name(),
        result.customer().type(),
        result.customer().gender(),
        result.customer().dateOfBirth(),
        result.customer().email(),
        result.customer().phoneNumber()
    );
    return new InsuranceQuoteResponse(
        result.id(),
        result.productId(),
        result.offerId(),
        result.category(),
        result.totalMonthlyPremiumAmount(),
        result.totalCoverageAmount(),
        result.coverages(),
        result.assistances(),
        customer,
        result.insurancePolicyId(),
        result.issuedAt(),
        result.createdAt(),
        result.updatedAt()
    );
  }

}
