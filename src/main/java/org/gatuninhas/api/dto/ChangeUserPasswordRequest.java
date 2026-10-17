package org.gatuninhas.api.dto;

import org.gatuninhas.api.validation.StrongPassword;

import io.swagger.v3.oas.annotations.media.Schema;

public record ChangeUserPasswordRequest(
			@Schema(
				    description = "Mínimo de 8 caracteres, com ao menos uma letra maiúscula, uma minúscula, um número e um caractere especial",
				    example = "Gatinho@2026")
			@StrongPassword String password,
			@Schema(
				    description = "Mínimo de 8 caracteres, com ao menos uma letra maiúscula, uma minúscula, um número e um caractere especial",
				    example = "Gatinho@2026")
			@StrongPassword String newPassword
		) {

}
