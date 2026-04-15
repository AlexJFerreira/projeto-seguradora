package br.com.alex.project.core.domain;

import java.math.BigDecimal;

public record MonthlyPremiumAmount(
        BigDecimal maxAmount,
        BigDecimal minAmount,
        BigDecimal suggestedAmount
) {}
