package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.gatuninhas.api.model.MedicationRegimen;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record CreateMedicalPrescriptionRequest(
        @NotNull UUID historyId,
        @NotNull UUID medicationId,
        @NotNull MedicationRegimen regimen,
        @NotNull LocalDate startDate,
        LocalDate endDate,
        LocalDate boosterDate,
        String dose,
        String frequency,
        String batch,
        UUID previousPrescriptionId) {

    @JsonIgnore
    @AssertTrue(message = "Para o regime de uso periódico [PERIOD], a data de fim é obrigatória e não pode ser anterior à de início")
    public boolean isEndDateConsistent() {
        return regimen == null || regimen.validate(startDate, endDate);
    }
}