package org.gatuninhas.api.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.gatuninhas.api.model.UserInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

public interface UserInvitationRepository extends JpaRepository<UserInvitation, UUID> {

    Optional<UserInvitation> findByEmail(String email);

    Optional<UserInvitation> findByTokenHash(String tokenHash);

    @Modifying
    void deleteByExpiryDateBefore(Instant instant);
}