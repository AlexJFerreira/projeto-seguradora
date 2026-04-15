package br.com.alex.project.core.domain;

import br.com.alex.project.core.domain.exception.QuoteValidationException;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record Offer(
        UUID id,
        UUID productId,
        String name,
        OffsetDateTime createdAt,
        boolean active,
        Map<String, BigDecimal> coverages,
        List<String> assistances,
        MonthlyPremiumAmount monthlyPremiumAmount
) {

    public void validateIsActive() {
        if (!active) {
            throw new QuoteValidationException("Inactive offer: " + id);
        }
    }

}
