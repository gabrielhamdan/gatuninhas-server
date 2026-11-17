package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.MedicalPrescription;
import org.gatuninhas.api.model.MedicationRegimen;

public record MedicalPrescriptionDetailResponse(
        UUID id,
        MedicationDetailResponse medication,
        MedicationRegimen regimen,
        LocalDate startDate,
        LocalDate endDate,
        LocalDate boosterDate,
        String dose,
        String frequency,
        String batch,
        UUID previousPrescriptionId) {

    public MedicalPrescriptionDetailResponse(MedicalPrescription prescription) {
        this(
                prescription.getId(),
                MedicationDetailResponse.of(prescription.getMedication()),
                prescription.getRegimen(),
                prescription.getStartDate(),
                prescription.getEndDate(),
                prescription.getBoosterDate(),
                prescription.getDose(),
                prescription.getFrequency(),
                prescription.getBatch(),
        		prescription.getPreviousPrescription() != null ? prescription.getPreviousPrescription().getId() : null);
    }

    public static MedicalPrescriptionDetailResponse of(MedicalPrescription prescription) {
        return new MedicalPrescriptionDetailResponse(prescription);
    }

    public static List<MedicalPrescriptionDetailResponse> of(List<MedicalPrescription> prescriptions) {
        return prescriptions.stream().map(MedicalPrescriptionDetailResponse::new).toList();
    }
}