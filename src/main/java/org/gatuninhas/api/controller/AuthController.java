package org.gatuninhas.api.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.time.Duration;

import org.gatuninhas.api.dto.LoginRequest;
import org.gatuninhas.api.dto.LoginResponse;
import org.gatuninhas.api.service.AuthService;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Autenticação", description = "Login, refresh e logout de usuários")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
	
	private static final String REFRESH_COOKIE = "gtn_rftkn_ck";

    private final AuthService authService;
    
    private final Environment environment;
    
    @Value("${server.servlet.context-path}/auth")
    private String refreshCookiePath;

    @Operation(summary = "Login", description = "Autentica o usuário e retorna o access token; o refresh token retorna num cookie httpOnly.")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
    	var tokenPair = authService.login(request);
    	setRefreshCookie(response, tokenPair.refreshToken(), tokenPair.refreshExp());
        return ResponseEntity.ok(LoginResponse.of(tokenPair.accessToken(), tokenPair.accessExp(), tokenPair.userDetail()));
    }

    @Operation(summary = "Refresh token", description = "Retorna um novo token de acesso quando provido de um refresh token válido.")
    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(
            @CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token ausente");
        }
        var tokenPair = authService.refresh(refreshToken);
        setRefreshCookie(response, tokenPair.refreshToken(), tokenPair.refreshExp());
        return ResponseEntity.ok(LoginResponse.of(tokenPair.accessToken(), tokenPair.accessExp(), tokenPair.userDetail()));
    }

    
    @Operation(summary = "Logout", description = "Encerra a sessão do usuário.")
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@CookieValue(value = REFRESH_COOKIE, required = false) String refreshToken, HttpServletResponse response) {
    	if (refreshToken != null) authService.logout(refreshToken);
        clearRefreshCookie(response);
    }
    
    private void setRefreshCookie(HttpServletResponse response, String token, long maxAgeMs) {
        writeRefreshCookie(response, token, Duration.ofMillis(maxAgeMs));
    }

    private void clearRefreshCookie(HttpServletResponse response) {
        writeRefreshCookie(response, "", Duration.ZERO);
    }

    private void writeRefreshCookie(HttpServletResponse response, String value, Duration maxAge) {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        // Cross-site HTTPS (ex.: *.onrender.com) exige SameSite=None + Secure; localhost dev usa Lax sem HTTPS.
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE, value)
                .httpOnly(true)
                .secure(!isDev)
                .sameSite(isDev ? "Lax" : "None")
                .path(refreshCookiePath)
                .maxAge(maxAge)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
