package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.UserRole;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotNull UserRole role) {
}
