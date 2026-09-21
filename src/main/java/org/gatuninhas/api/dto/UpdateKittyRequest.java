package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.Sex;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateKittyRequest(
			@NotNull UUID id,
			@NotBlank String name,
			@NotNull Sex sex,
			String intakeNotes,
			String temperament
		) {

}
