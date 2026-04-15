package br.com.alex.project.core.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record InsuranceQuoteResult(
        Long id,
        String productId,
        String offerId,
        String category,
        BigDecimal totalMonthlyPremiumAmount,
        BigDecimal totalCoverageAmount,
        Map<String, BigDecimal> coverages,
        List<String> assistances,
        Customer customer,
        String insurancePolicyId,
        LocalDateTime issuedAt,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
