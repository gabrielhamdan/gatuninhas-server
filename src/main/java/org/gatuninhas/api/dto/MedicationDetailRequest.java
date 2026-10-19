package org.gatuninhas.api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicationDetailRequest(
        @NotNull UUID id,
        @NotBlank String name,
        @NotBlank String laboratory,
        @NotNull UUID typeId) {
}
