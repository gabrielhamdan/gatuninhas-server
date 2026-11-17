package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.gatuninhas.api.model.MedicalPrescription;

public record BoosterCandidateResponse(
        UUID id,
        String medicationName,
        LocalDate startDate,
        LocalDate boosterDate) {

    public static BoosterCandidateResponse of(MedicalPrescription p) {
        return new BoosterCandidateResponse(p.getId(), p.getMedication().getName(), p.getStartDate(), p.getBoosterDate());
    }
}