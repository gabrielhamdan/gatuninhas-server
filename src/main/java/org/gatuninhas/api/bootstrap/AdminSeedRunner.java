package org.gatuninhas.api.bootstrap;

import java.time.Instant;

import org.gatuninhas.api.dto.CreateInvitationRequest;
import org.gatuninhas.api.model.UserRole;
import org.gatuninhas.api.repository.UserInvitationRepository;
import org.gatuninhas.api.repository.UserRepository;
import org.gatuninhas.api.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeedRunner implements ApplicationRunner {

    private final UserRepository userRepository;
    private final UserInvitationRepository invitationRepository;
    private final UserService userService;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.admin.name}")
    private String adminName;

    @Override
    public void run(ApplicationArguments args) {
        if (adminEmail.isBlank() || userRepository.existsByRole(UserRole.ADMIN)) return;

        boolean hasValidInvitation = invitationRepository.findByEmail(adminEmail)
                .map(invitation -> invitation.getExpiryDate().isAfter(Instant.now()))
                .orElse(false);
        
        if (hasValidInvitation) return;

        try {
        	userService.invite(new CreateInvitationRequest(adminName, adminEmail, UserRole.ADMIN));
        } catch (Exception e) {
            log.error("Falha ao criar o convite do primeiro admin", e);
        }
    }
}
