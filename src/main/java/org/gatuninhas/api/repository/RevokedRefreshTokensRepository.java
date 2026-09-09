package org.gatuninhas.api.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.gatuninhas.api.model.RevokedRefreshToken;
import org.gatuninhas.api.model.User;

public interface RevokedRefreshTokensRepository extends JpaRepository<RevokedRefreshToken, UUID> {

    Optional<RevokedRefreshToken> findByJti(String token);
    
}
