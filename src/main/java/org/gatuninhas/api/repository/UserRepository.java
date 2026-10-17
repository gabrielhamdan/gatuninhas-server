package org.gatuninhas.api.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.gatuninhas.api.model.User;
import org.gatuninhas.api.model.UserRole;

public interface UserRepository extends JpaRepository<User, UUID> {
	
	Optional<User> findByLogin(String login);

	boolean existsByLogin(String login);

    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);

	boolean existsByRole(UserRole admin);
}
