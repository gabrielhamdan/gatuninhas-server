package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.MedicalTest;
import org.gatuninhas.api.util.WebUtil;

public record MedicalTestDetailResponse(
			UUID id,
			boolean hasAttachment,
			String testType
		) {
	
	public MedicalTestDetailResponse(MedicalTest test) {
		this(test.getId(), test.getAttachment() != null, test.getTestType().getName());
	}
	
	public static MedicalTestDetailResponse of(MedicalTest test) {
		return new MedicalTestDetailResponse(test);
	}

	public static List<MedicalTestDetailResponse> of(List<MedicalTest> medicalTests) {
		return medicalTests.stream().map(MedicalTestDetailResponse::new).toList();
	}

}
