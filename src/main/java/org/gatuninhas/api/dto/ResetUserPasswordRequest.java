package org.gatuninhas.api.dto;

import org.gatuninhas.api.validation.StrongPassword;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record ResetUserPasswordRequest(
			@NotBlank String token,
			@Schema(
				    description = "Mínimo de 8 caracteres, com ao menos uma letra maiúscula, uma minúscula, um número e um caractere especial",
				    example = "Gatinho@2026")
			@StrongPassword String password
		) {

}
