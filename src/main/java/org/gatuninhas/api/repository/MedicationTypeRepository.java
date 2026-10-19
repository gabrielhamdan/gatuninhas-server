package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.MedicationType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicationTypeRepository extends JpaRepository<MedicationType, UUID> {
	
	boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
    
}
