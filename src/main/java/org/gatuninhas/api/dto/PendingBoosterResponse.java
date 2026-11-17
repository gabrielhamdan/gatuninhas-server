package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import org.gatuninhas.api.model.BoosterStatus;
import org.gatuninhas.api.model.MedicalPrescription;

public record PendingBoosterResponse(
        UUID prescriptionId,
        UUID kittyId,
        String kittyName,
        MedicationDetailResponse medication,
        LocalDate boosterDate,
        BoosterStatus status) {

    public static PendingBoosterResponse of(MedicalPrescription p) {
        var kitty = p.getClinicalHistory().getKitty();
        return new PendingBoosterResponse(p.getId(), kitty.getId(), kitty.getName(),
                MedicationDetailResponse.of(p.getMedication()), p.getBoosterDate(), BoosterStatus.OVERDUE);
    }
}
