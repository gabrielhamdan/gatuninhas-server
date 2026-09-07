package org.gatuninhas.api.exception;

public enum ApiErrorMessage {
	
	INVALID_TOKEN("Token inválido ou expirado."),
    INCORRECT_PASSWORD("Senha incorreta."),
    UNEXPECTED_ERR("Ocorreu um erro inesperado no servidor.");

    public final String MESSAGE;

    ApiErrorMessage(String msg) {
        MESSAGE = msg;
    }

}
