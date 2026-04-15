package br.com.alex.project.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Schema(description = "Request payload for creating an insurance quote")
public record InsuranceQuoteRequest(
    @Schema(description = "Product ID", example = "1b2da7cc-b367-4196-8a78-9cfeec21f587")
    @NotNull @JsonProperty("product_id") UUID productId,

    @Schema(description = "Offer ID", example = "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56")
    @NotNull @JsonProperty("offer_id") UUID offerId,

    @Schema(description = "Insurance category", example = "HOME")
    @NotBlank String category,

    @Schema(description = "Total monthly premium amount", example = "75.25")
    @NotNull @Positive @JsonProperty("total_monthly_premium_amount") BigDecimal totalMonthlyPremiumAmount,

    @Schema(description = "Total coverage amount", example = "825000.00")
    @NotNull @Positive @JsonProperty("total_coverage_amount") BigDecimal totalCoverageAmount,

    @Schema(description = "Contracted coverages with their respective amounts",
        example = "{\"Fire\": 250000.00, \"Natural disasters\": 500000.00}")
    @NotEmpty Map<String, BigDecimal> coverages,

    @Schema(description = "Contracted assistances", example = "[\"24h Locksmith\"]")
    @NotEmpty List<String> assistances,

    @Schema(description = "Customer data")
    @NotNull @Valid CustomerRequest customer
) {
}
