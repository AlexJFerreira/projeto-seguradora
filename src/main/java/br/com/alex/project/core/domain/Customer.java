package br.com.alex.project.core.domain;

import java.time.LocalDate;

public record Customer(
        String documentNumber,
        String name,
        String type,
        String gender,
        LocalDate dateOfBirth,
        String email,
        Long phoneNumber
) {}
