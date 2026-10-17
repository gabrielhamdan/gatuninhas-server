package org.gatuninhas.api.dto;

import org.gatuninhas.api.validation.StrongPassword;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompleteRegistrationRequest(
        @NotBlank String token,
        @Size(min = 3, max = 30)
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "O login aceita apenas letras, números, ponto, hífen e sublinhado")
        @NotBlank String login,
        @Schema(
        	    description = "Mínimo de 8 caracteres, com ao menos uma letra maiúscula, uma minúscula, um número e um caractere especial",
        	    example = "Gatinho@2026")
        @NotBlank @StrongPassword String password,
        @NotBlank String name) {
}
