package br.com.alex.project.infrastructure.persistence.document;

import java.time.LocalDate;

public record CustomerDocument(
        String documentNumber,
        String name,
        String type,
        String gender,
        LocalDate dateOfBirth,
        String email,
        Long phoneNumber
) {}
