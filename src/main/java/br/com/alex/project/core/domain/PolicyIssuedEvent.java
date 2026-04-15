package br.com.alex.project.core.domain;

import java.time.LocalDateTime;

public record PolicyIssuedEvent(
        String policyId,
        Long quoteId,
        LocalDateTime issuedAt
) {}
