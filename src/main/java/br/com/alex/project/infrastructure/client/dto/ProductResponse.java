package br.com.alex.project.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        @JsonProperty("created_at") OffsetDateTime createdAt,
        boolean active,
        List<UUID> offers
) {}
