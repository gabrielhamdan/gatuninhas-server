package org.gatuninhas.api.dto;

import org.springframework.http.HttpStatus;

public record ApiGenericResponse(int code, String message) {
	
	public ApiGenericResponse(HttpStatus status, String message) {
		this(status.value(), message);
	}

}
