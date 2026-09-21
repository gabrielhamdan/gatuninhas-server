package org.gatuninhas.api.dto;

public record TokenPair(
        String accessToken,
        String refreshToken,
        long accessExp,
        long refreshExp,
        UserDetail userDetail) {

    public static TokenPair of(String accessToken, String refreshToken, long accessExp, long refreshExp, UserDetail userDetail) {
        return new TokenPair(accessToken, refreshToken, accessExp, refreshExp, userDetail);
    }
}
