package org.gatuninhas.api.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.gatuninhas.api.model.RevokedRefreshToken;
import org.gatuninhas.api.model.User;

public interface RevokedRefreshTokensRepository extends JpaRepository<RevokedRefreshToken, UUID> {

    Optional<RevokedRefreshToken> findByJti(String token);

    @Modifying
	void deleteByExpiryDateBefore(Instant now);
    
}
