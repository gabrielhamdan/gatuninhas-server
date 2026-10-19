package org.gatuninhas.api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicationTypeDetailRequest(
        @NotNull UUID id,
        @NotBlank String name) {
}
