package org.gatuninhas.api.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Adoption;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdoptionRepository extends JpaRepository<Adoption, UUID> {

	boolean existsByKittyIdAndReturnDateIsNull(UUID kittyId);

	boolean existsByKittyId(UUID kittyId);

	boolean existsByAdopterId(UUID adopterId);

	@Override
	@EntityGraph(attributePaths = {"kitty", "adopter"})
	Page<Adoption> findAll(Pageable pageable);

	@EntityGraph(attributePaths = {"kitty", "adopter"})
	Page<Adoption> findByKittyId(UUID kittyId, Pageable pageable);

	@EntityGraph(attributePaths = {"kitty", "adopter"})
	Page<Adoption> findByAdopterId(UUID adopterId, Pageable pageable);

	@EntityGraph(attributePaths = "kitty")
	List<Adoption> findByAdopterIdOrderByAdoptionDateDesc(UUID adopterId);

	@EntityGraph(attributePaths = "kitty")
	List<Adoption> findByAdopterIdIn(Collection<UUID> adopterIds);
	
	int countByAdoptionDateBetweenAndReturnDateIsNull(LocalDate startDate, LocalDate endDate);

    int countByReturnDateIsNull();
	
}
