package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.MedicationType;

public record MedicationTypeDetailResponse(UUID id, String name) {

    public MedicationTypeDetailResponse(MedicationType type) {
        this(type.getId(), type.getName());
    }

    public static MedicationTypeDetailResponse of(MedicationType type) {
        return new MedicationTypeDetailResponse(type);
    }

    public static List<MedicationTypeDetailResponse> of(List<MedicationType> types) {
        return types.stream().map(MedicationTypeDetailResponse::new).toList();
    }
}