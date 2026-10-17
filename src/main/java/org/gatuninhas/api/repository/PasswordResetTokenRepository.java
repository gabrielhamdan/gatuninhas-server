package org.gatuninhas.api.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.gatuninhas.api.model.PasswordResetToken;
import org.gatuninhas.api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, UUID> {

    Optional<PasswordResetToken> findByUser(User user);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    @Modifying
    void deleteByExpiryDateBefore(Instant instant);
    
}
