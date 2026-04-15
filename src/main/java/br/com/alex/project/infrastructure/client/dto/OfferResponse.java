package br.com.alex.project.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record OfferResponse(
        UUID id,
        @JsonProperty("product_id") UUID productId,
        String name,
        @JsonProperty("created_at") OffsetDateTime createdAt,
        boolean active,
        Map<String, BigDecimal> coverages,
        List<String> assistances,
        @JsonProperty("monthly_premium_amount") MonthlyPremiumAmountResponse monthlyPremiumAmount
) {}
