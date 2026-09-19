package org.gatuninhas.api.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import org.gatuninhas.api.dto.LoginRequest;
import org.gatuninhas.api.dto.TokenPair;
import org.gatuninhas.api.dto.UserDetail;
import org.gatuninhas.api.model.RevokedRefreshToken;
import org.gatuninhas.api.model.User;
import org.gatuninhas.api.repository.RevokedRefreshTokensRepository;
import org.gatuninhas.api.repository.UserRepository;
import org.gatuninhas.api.security.JwtService;

import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final RevokedRefreshTokensRepository revokedRefreshTokenRepository;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	@Transactional
	public TokenPair login(LoginRequest request) {
		authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));

		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

		return issueTokenPair(user);
	}

	@Transactional
	public TokenPair refresh(String refreshToken) {
		DecodedJWT jwt;
		try {
			jwt = jwtService.parseAndValidateRefreshToken(refreshToken);
		} catch (JWTVerificationException e) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token inválido ou expirado");
		}

		RevokedRefreshToken revokedRefreshToken = revokedRefreshTokenRepository.findByJti(jwt.getId()).orElse(null);

		if (revokedRefreshToken != null) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Refresh token revogado");
		}

		User user = userRepository.findByEmail(jwt.getSubject())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário não encontrado"));

		revokedRefreshTokenRepository
				.save(RevokedRefreshToken.builder().jti(jwt.getId()).expiryDate(jwt.getExpiresAtAsInstant()).build());

		return issueTokenPair(user);
	}

	@Transactional
	public void logout(String refreshToken) {
		DecodedJWT decodedRefreshToken = jwtService.parseAndValidateRefreshToken(refreshToken);

		RevokedRefreshToken revokedRefreshToken = RevokedRefreshToken.builder().jti(decodedRefreshToken.getId())
				.expiryDate(decodedRefreshToken.getExpiresAtAsInstant()).build();

		revokedRefreshTokenRepository.save(revokedRefreshToken);
	}

	private TokenPair issueTokenPair(User user) {
		return TokenPair.of(jwtService.generateAccessToken(user), jwtService.generateRefreshToken(user), jwtService.getAccessExpirationMs(), jwtService.getRefreshExpirationMs(), UserDetail.of(user));
	}

}
