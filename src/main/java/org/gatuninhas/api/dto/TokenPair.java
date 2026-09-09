package org.gatuninhas.api.dto;

public record TokenPair(
        String accessToken,
        String refreshToken,
        long accessExp,
        long refreshExp) {

    public static TokenPair of(String accessToken, String refreshToken, long accessExp, long refreshExp) {
        return new TokenPair(accessToken, refreshToken, accessExp, refreshExp);
    }
}
