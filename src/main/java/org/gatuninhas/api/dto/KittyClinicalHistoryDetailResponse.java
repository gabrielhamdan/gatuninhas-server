package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.ClinicalSigns;
import org.gatuninhas.api.model.KittyClinicalHistory;

public record KittyClinicalHistoryDetailResponse(
			UUID id,
			ClinicalSigns clinicalSigns,
			List<MedicalTreatmentDetailResponse> medicalTreatments,
			List<MedicalConditionDetailResponse> medicalConditions,
			List<MedicalTestDetailResponse> medicalTests,
			List<MedicalPrescriptionDetailResponse> medicalPrescriptions
		) {

	public static KittyClinicalHistoryDetailResponse of(KittyClinicalHistory history) {
		return new KittyClinicalHistoryDetailResponse(
					history.getId(),
					history.getClinicalSigns(),
					MedicalTreatmentDetailResponse.of(history.getMedicalTreatments()),
					MedicalConditionDetailResponse.of(history.getMedicalConditions()),
					MedicalTestDetailResponse.of(history.getMedicalTests()),
					MedicalPrescriptionDetailResponse.of(history.getMedicalPrescriptions())
				);
	}
	
}
