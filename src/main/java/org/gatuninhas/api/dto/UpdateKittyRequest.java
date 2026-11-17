package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.model.Sex;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateKittyRequest(
			@NotNull UUID id,
			@NotBlank String name,
			@NotNull KittyStatus status,
			@NotNull Sex sex,
			@NotNull @Valid KittyDob dob,
			@NotNull KittyCoatRequest coat,
			String intakeNotes,
			String temperament,
			String observations
		) {

}
