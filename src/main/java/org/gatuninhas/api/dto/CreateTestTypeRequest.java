package org.gatuninhas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTestTypeRequest(@NotBlank String name) {
}
