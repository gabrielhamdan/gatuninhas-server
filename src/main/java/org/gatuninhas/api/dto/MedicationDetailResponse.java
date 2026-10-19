package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Medication;

public record MedicationDetailResponse(UUID id, String name, String laboratory, MedicationTypeDetailResponse type) {

    public MedicationDetailResponse(Medication medication) {
        this(medication.getId(), medication.getName(), medication.getLaboratory(),
                MedicationTypeDetailResponse.of(medication.getType()));
    }

    public static MedicationDetailResponse of(Medication medication) {
        return new MedicationDetailResponse(medication);
    }

    public static List<MedicationDetailResponse> of(List<Medication> medications) {
        return medications.stream().map(MedicationDetailResponse::new).toList();
    }
}
