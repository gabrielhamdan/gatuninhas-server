package org.gatuninhas.api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record ClinicalSignsUpdateRequest(
			@NotNull UUID kittyId,
			@NotNull boolean respiratory,
			@NotNull boolean ocular,
			@NotNull boolean vomiting,
			@NotNull boolean diarrhea
		) {

}
