package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.ConditionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicalConditionDetailRequest(
			@NotNull UUID id,
	        @NotBlank String name,
	        String description,
	        @NotNull ConditionType type
		) {

}
