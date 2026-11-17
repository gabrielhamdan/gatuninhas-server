package org.gatuninhas.api.repository;

import java.time.Instant;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KittyRepository extends JpaRepository<Kitty, UUID>{
	
	@Modifying
	@Query("update Kitty k set k.lastModified = :now where k.id = :id")
	void touch(@Param("id") UUID id, @Param("now") Instant now);

	default void touch(UUID id) {
	    touch(id, Instant.now());
	}

}
