package br.com.alex.project.core.domain;

import br.com.alex.project.core.domain.exception.QuoteValidationException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record Product(
        UUID id,
        String name,
        OffsetDateTime createdAt,
        boolean active,
        List<UUID> offers
) {

    public void validateIsActive() {
        if (!active) {
            throw new QuoteValidationException("Inactive product: " + id);
        }
    }

    public void validateContainsOffer(UUID offerId) {
        if (!offers.contains(offerId)) {
            throw new QuoteValidationException("Offer " + offerId + " does not belong to product " + id);
        }
    }

}
