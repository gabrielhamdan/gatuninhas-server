package org.gatuninhas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMedicationTypeRequest(@NotBlank String name) {
}
