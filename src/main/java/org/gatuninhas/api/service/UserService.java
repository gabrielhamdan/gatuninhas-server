package org.gatuninhas.api.service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.gatuninhas.api.dto.ApiPaginationDto;
import org.gatuninhas.api.dto.ChangeUserPasswordRequest;
import org.gatuninhas.api.dto.CompleteRegistrationRequest;
import org.gatuninhas.api.dto.CreateInvitationRequest;
import org.gatuninhas.api.dto.ListUsersResponse;
import org.gatuninhas.api.dto.RecoverUserPasswordRequest;
import org.gatuninhas.api.dto.ResetUserPasswordRequest;
import org.gatuninhas.api.dto.SetUserEnabledRequest;
import org.gatuninhas.api.dto.UpdateUserRequest;
import org.gatuninhas.api.dto.UserDetail;
import org.gatuninhas.api.dto.UserInvitationDetail;
import org.gatuninhas.api.exception.ApiErrorException;
import org.gatuninhas.api.model.PasswordResetToken;
import org.gatuninhas.api.model.User;
import org.gatuninhas.api.model.UserInvitation;
import org.gatuninhas.api.repository.PasswordResetTokenRepository;
import org.gatuninhas.api.repository.UserInvitationRepository;
import org.gatuninhas.api.repository.UserRepository;
import org.gatuninhas.api.util.DurationFormatter;
import org.gatuninhas.api.util.SecureTokens;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
	
    private final UserInvitationRepository invitationRepository;
    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    @Value("${app.frontend-url}")
    private String frontendUrl;
    
    @Value("${app.secure-token.invitation.validity}")
    private Duration invitationValidity;

    @Value("${app.secure-token.password-reset.validity}")
    private Duration passwordResetValidity;
	
	public ApiPaginationDto<ListUsersResponse> findAll(Pageable pageable) {
		var users = userRepository.findAll(pageable);
		
		return new ApiPaginationDto<>(users, ListUsersResponse::new);
	}
	
	public UserDetail findById(UUID id) {
		var user = userRepository.findById(id).orElseThrow(EntityNotFoundException::new);
		
		return UserDetail.of(user); 
	}
	
	@Transactional
	public void setEnabled(SetUserEnabledRequest request) {
		var user = userRepository.findById(request.id()).orElseThrow(EntityNotFoundException::new);
		user.setEnabled(request.enabled());
		
		userRepository.save(user);
	}
	
	@Transactional
	public void recoverPassword(RecoverUserPasswordRequest request) {
		var user = userRepository.findByEmail(request.email()).orElse(null);
		
		if (user == null || !user.isEnabled())
			return;
		
		var pwdReset = passwordResetTokenRepository.findByUser(user).orElseGet(PasswordResetToken::new);
		
		String token = SecureTokens.generate();
		
		pwdReset.setUser(user);
		pwdReset.setTokenHash(SecureTokens.hash(token));
		pwdReset.setExpiryDate(Instant.now().plus(passwordResetValidity));
		
		passwordResetTokenRepository.save(pwdReset);
		
		mailService.send(
				request.email(),
                "[Gatuninhas] Redefinição de senha",
                "password-reset",
                Map.of("name", user.getName(), "link", frontendUrl + "/recover-pwd/" + token, "expiresIn", DurationFormatter.humanize(passwordResetValidity)));
	}
	
	@Transactional
	public void resetPassword(ResetUserPasswordRequest request) {
		var pwdReset = passwordResetTokenRepository.findByTokenHash(SecureTokens.hash(request.token()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido ou expirado"));
		
		if (pwdReset.getExpiryDate().isBefore(Instant.now())) {
			passwordResetTokenRepository.delete(pwdReset);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link expirado");
        }
		
		var user = pwdReset.getUser();
		user.setPassword(passwordEncoder.encode(request.password()));
		
		userRepository.save(user);
		
		passwordResetTokenRepository.delete(pwdReset);
	}
	
	@Transactional
	public void changePassword(UUID userId, ChangeUserPasswordRequest request) {
		var user = userRepository.findById(userId).orElseThrow(EntityNotFoundException::new);
		
		if (!passwordEncoder.matches(request.password(), user.getPassword()))
			throw new ApiErrorException(HttpStatus.UNAUTHORIZED, "A senha informada está incorreta");
		
		user.setPassword(passwordEncoder.encode(request.newPassword()));
		
		userRepository.save(user);
	}
	
	@Transactional
	public UserDetail update(UUID userId, UpdateUserRequest request) {
		var user = userRepository.findById(userId).orElseThrow(EntityNotFoundException::new);
		
		user.setName(request.name());
		user.setEmail(request.email());
		userRepository.save(user);
		
		return UserDetail.of(user);
	}
	
	@Transactional
    public void invite(CreateInvitationRequest request) {
        if (userRepository.existsByEmail(request.email()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um usuário com este e-mail");

        UserInvitation invitation = invitationRepository.findByEmail(request.email())
                .orElseGet(UserInvitation::new);

        String token = SecureTokens.generate();

        invitation.setName(request.name());
        invitation.setEmail(request.email());
        invitation.setRole(request.role());
        invitation.setTokenHash(SecureTokens.hash(token));
        invitation.setExpiryDate(Instant.now().plus(invitationValidity));
        invitationRepository.save(invitation);

        mailService.send(
                request.email(),
                "[Gatuninhas] Cadastro de usuário",
                "invitation",
                Map.of("name", request.name(), "link", frontendUrl + "/new-user/" + token, "expiresIn", DurationFormatter.humanize(invitationValidity)));
    }

	@Transactional
    public void register(CompleteRegistrationRequest request) {
        UserInvitation invitation = invitationRepository.findByTokenHash(SecureTokens.hash(request.token()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido ou expirado"));

        if (invitation.getExpiryDate().isBefore(Instant.now())) {
            invitationRepository.delete(invitation);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link expirado");
        }
        
        String login = request.login().toLowerCase();

        if (userRepository.existsByLogin(login))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Login já em uso");

        String name = request.name() != null && !request.name().isBlank() ? request.name() : invitation.getName();

        userRepository.save(User.builder()
        		.login(login)
                .name(name)
                .email(invitation.getEmail())
                .password(passwordEncoder.encode(request.password()))
                .role(invitation.getRole())
                .build());

        invitationRepository.delete(invitation);
    }

	public UserInvitationDetail acceptInvitation(String token) {
		UserInvitation invitation = invitationRepository.findByTokenHash(SecureTokens.hash(token))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido ou expirado"));
		
		return UserInvitationDetail.of(invitation);
	}
	
}
