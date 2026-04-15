package br.com.alex.project.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Schema(description = "Insurance quote data")
public record InsuranceQuoteResponse(
        @Schema(description = "Sequential quote ID", example = "1")
        Long id,

        @Schema(description = "Product ID", example = "1b2da7cc-b367-4196-8a78-9cfeec21f587")
        @JsonProperty("product_id") String productId,

        @Schema(description = "Offer ID", example = "adc56d77-348c-4bf0-a9f2-0cb8d7c70c56")
        @JsonProperty("offer_id") String offerId,

        @Schema(description = "Insurance category", example = "HOME")
        String category,

        @Schema(description = "Total monthly premium amount", example = "75.25")
        @JsonProperty("total_monthly_premium_amount") BigDecimal totalMonthlyPremiumAmount,

        @Schema(description = "Total coverage amount", example = "825000.00")
        @JsonProperty("total_coverage_amount") BigDecimal totalCoverageAmount,

        @Schema(description = "Contracted coverages with their respective amounts")
        Map<String, BigDecimal> coverages,

        @Schema(description = "Contracted assistances")
        List<String> assistances,

        @Schema(description = "Customer data")
        CustomerResponse customer,

        @Schema(description = "Issued policy ID (populated after policy issuance)", example = "POL-2024-000001")
        @JsonProperty("insurance_policy_id") String insurancePolicyId,

        @Schema(description = "Policy issuance date and time", example = "2024-06-01T10:30:00")
        @JsonProperty("issued_at") LocalDateTime issuedAt,

        @Schema(description = "Quote creation date and time", example = "2024-06-01T10:00:00")
        @JsonProperty("created_at") LocalDateTime createdAt,

        @Schema(description = "Quote last update date and time", example = "2024-06-01T10:30:00")
        @JsonProperty("updated_at") LocalDateTime updatedAt
) {}
