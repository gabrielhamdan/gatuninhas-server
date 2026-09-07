package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.Sex;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateKittyRequest(
			@NotBlank String name,
			@NotNull Sex sex,
			MultipartFile profileImage,
			String intakeNotes,
			String temperament
		) {

}
