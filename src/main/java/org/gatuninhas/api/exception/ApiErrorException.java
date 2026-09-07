package org.gatuninhas.api.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;

@Getter
public class ApiErrorException extends RuntimeException {
	
	private final HttpStatus httpStatus;

    public ApiErrorException(HttpStatus httpStatus, String msg) {
        super(msg);
        this.httpStatus = httpStatus;
    }

    public ApiErrorException(HttpStatus httpStatus, ApiErrorMessage apiErrorMessage) {
        super(apiErrorMessage.MESSAGE);
        this.httpStatus = httpStatus;
    }

}
