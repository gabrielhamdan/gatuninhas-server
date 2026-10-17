package org.gatuninhas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateUserRequest(
			@NotBlank String name, 
			@NotBlank String email
		) {

}
