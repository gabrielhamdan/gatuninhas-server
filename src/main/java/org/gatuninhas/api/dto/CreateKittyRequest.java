package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.Sex;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateKittyRequest(
			@NotBlank String name,
			@NotNull Sex sex,
			@NotNull @Valid KittyDob dob,
			@NotNull KittyCoatRequest coat,
			MultipartFile profileImage,
			String intakeNotes,
			String temperament,
			String observations
		) {

}
