package org.gatuninhas.api.dto;

public record LoginResponse(String token, long expiresInMs, UserDetail user) {
	
	public static LoginResponse of(String token, long expiresInMs, UserDetail user) {
		return new LoginResponse(token, expiresInMs, user);
	}

}
