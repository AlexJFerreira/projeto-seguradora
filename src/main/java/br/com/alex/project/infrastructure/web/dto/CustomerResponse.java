package br.com.alex.project.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Customer data")
public record CustomerResponse(
        @Schema(description = "CPF or CNPJ without formatting", example = "36205578900")
        @JsonProperty("document_number") String documentNumber,

        @Schema(description = "Full name", example = "John Wick")
        String name,

        @Schema(description = "Person type: NATURAL or LEGAL", example = "NATURAL")
        String type,

        @Schema(description = "Gender: MALE, FEMALE or OTHER", example = "MALE")
        String gender,

        @Schema(description = "Date of birth", example = "1973-05-02")
        @JsonProperty("date_of_birth") LocalDate dateOfBirth,

        @Schema(description = "Email address", example = "johnwick@gmail.com")
        String email,

        @Schema(description = "Phone number (digits only)", example = "11950503030")
        @JsonProperty("phone_number") Long phoneNumber
) {}
