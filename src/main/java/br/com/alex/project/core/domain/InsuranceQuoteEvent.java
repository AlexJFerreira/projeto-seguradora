package br.com.alex.project.core.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record InsuranceQuoteEvent(
        Long id,
        String productId,
        String offerId,
        String category,
        BigDecimal totalMonthlyPremiumAmount,
        BigDecimal totalCoverageAmount,
        Map<String, BigDecimal> coverages,
        List<String> assistances
) {}
