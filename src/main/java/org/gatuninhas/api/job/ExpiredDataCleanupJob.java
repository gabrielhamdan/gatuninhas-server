package org.gatuninhas.api.job;

import java.time.Instant;

import org.gatuninhas.api.repository.PasswordResetTokenRepository;
import org.gatuninhas.api.repository.RevokedRefreshTokensRepository;
import org.gatuninhas.api.repository.UserInvitationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExpiredDataCleanupJob {

    private final UserInvitationRepository invitationRepository;
    private final RevokedRefreshTokensRepository revokedRefreshTokensRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Scheduled(cron = "0 0 3 * * *")
    @Transactional
    public void cleanup() {
        Instant now = Instant.now();
        invitationRepository.deleteByExpiryDateBefore(now);
        revokedRefreshTokensRepository.deleteByExpiryDateBefore(now);
        passwordResetTokenRepository.deleteByExpiryDateBefore(now);
    }
}