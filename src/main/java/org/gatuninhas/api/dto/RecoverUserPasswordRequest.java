package org.gatuninhas.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RecoverUserPasswordRequest(@NotBlank @Email String email) {

}
