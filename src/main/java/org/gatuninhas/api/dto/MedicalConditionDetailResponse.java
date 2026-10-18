package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.ConditionType;
import org.gatuninhas.api.model.MedicalCondition;

public record MedicalConditionDetailResponse(
			UUID id,
			String name,
			ConditionType type
		) {
	
	public MedicalConditionDetailResponse(MedicalCondition condition) {
		this(condition.getId(), condition.getName(), condition.getType());
	}
	
	public static MedicalConditionDetailResponse of(MedicalCondition condition) {
        return new MedicalConditionDetailResponse(condition);
    }

	public static List<MedicalConditionDetailResponse> of(List<MedicalCondition> medicalConditions) {
		return medicalConditions.stream().map(MedicalConditionDetailResponse::new).toList();
	}

}
