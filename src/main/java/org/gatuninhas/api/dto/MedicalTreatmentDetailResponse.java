package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.MedicalTreatment;

public record MedicalTreatmentDetailResponse(UUID id, String description, LocalDate startDate, LocalDate endDate) {

	public MedicalTreatmentDetailResponse(MedicalTreatment medicalTreatment) {
		this(
				medicalTreatment.getId(), 
				medicalTreatment.getDescription(), 
				medicalTreatment.getStartDate(),
				medicalTreatment.getEndDate()
			);
	}
	
	public static MedicalTreatmentDetailResponse of(MedicalTreatment treatment) {
		return new MedicalTreatmentDetailResponse(treatment);
	}

	public static List<MedicalTreatmentDetailResponse> of(List<MedicalTreatment> medicalTreatments) {
		return medicalTreatments.stream().map(MedicalTreatmentDetailResponse::new).toList();
	}

}
