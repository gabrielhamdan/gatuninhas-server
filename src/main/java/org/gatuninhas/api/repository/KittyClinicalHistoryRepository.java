package org.gatuninhas.api.repository;

import java.util.Optional;
import java.util.UUID;

import org.gatuninhas.api.model.KittyClinicalHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyClinicalHistoryRepository extends JpaRepository<KittyClinicalHistory, UUID>  {

	Optional<KittyClinicalHistory> findByKittyId(UUID id);

}
