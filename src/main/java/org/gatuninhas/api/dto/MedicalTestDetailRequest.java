package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record MedicalTestDetailRequest(@NotNull UUID id, @NotNull UUID testTypeId, @NotNull LocalDate testDate) {

}
