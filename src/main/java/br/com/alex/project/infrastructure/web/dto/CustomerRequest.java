package br.com.alex.project.infrastructure.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

@Schema(description = "Customer data")
public record CustomerRequest(
        @Schema(description = "CPF or CNPJ without formatting", example = "36205578900")
        @NotBlank @JsonProperty("document_number") String documentNumber,

        @Schema(description = "Full name", example = "John Wick")
        @NotBlank String name,

        @Schema(description = "Person type: NATURAL or LEGAL", example = "NATURAL")
        @NotBlank String type,

        @Schema(description = "Gender: MALE, FEMALE or OTHER", example = "MALE")
        @NotBlank String gender,

        @Schema(description = "Date of birth", example = "1973-05-02")
        @NotNull @JsonProperty("date_of_birth") LocalDate dateOfBirth,

        @Schema(description = "Email address", example = "johnwick@gmail.com")
        @NotBlank @Email String email,

        @Schema(description = "Phone number (digits only)", example = "11950503030")
        @NotNull @Positive @JsonProperty("phone_number") Long phoneNumber
) {}
