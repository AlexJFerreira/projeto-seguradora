package br.com.alex.project.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Error response")
public record ErrorResponse(
        @Schema(description = "HTTP error code", example = "422")
        int status,

        @Schema(description = "Error description", example = "Inactive product: 1b2da7cc-b367-4196-8a78-9cfeec21f587")
        String message,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        @Schema(description = "Field-level validation errors (present only on 400 responses)")
        List<FieldError> fields
) {

    public ErrorResponse(int status, String message) {
        this(status, message, null);
    }

    @Schema(description = "Rejected field detail")
    public record FieldError(
            @Schema(description = "Field path", example = "customer.email")
            String field,
            @Schema(description = "Rejection reason", example = "must be a well-formed email address")
            String message
    ) {}
}
