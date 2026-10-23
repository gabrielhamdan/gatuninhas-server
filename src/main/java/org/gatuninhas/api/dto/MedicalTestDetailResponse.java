package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.MedicalTest;
import org.gatuninhas.api.util.WebUtil;

public record MedicalTestDetailResponse(
			UUID id,
			LocalDate testDate,
			boolean hasAttachment,
			UUID testTypeId,
			String testType
		) {
	
	public MedicalTestDetailResponse(MedicalTest test) {
		this(test.getId(), test.getTestDate(), test.getAttachment() != null, test.getTestType().getId(), test.getTestType().getName());
	}
	
	public static MedicalTestDetailResponse of(MedicalTest test) {
		return new MedicalTestDetailResponse(test);
	}

	public static List<MedicalTestDetailResponse> of(List<MedicalTest> medicalTests) {
		return medicalTests.stream().map(MedicalTestDetailResponse::new).toList();
	}

}
