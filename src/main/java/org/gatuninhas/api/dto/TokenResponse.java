package org.gatuninhas.api.dto;

public record TokenResponse(String token, long expiresInMs) {
	
	public static TokenResponse of(String token, long expiresInMs) {
		return new TokenResponse(token, expiresInMs);
	}

}
