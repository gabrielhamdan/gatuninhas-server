package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.Medication;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicationRepository extends JpaRepository<Medication, UUID> {

	boolean existsByNameIgnoreCaseAndLaboratoryIgnoreCase(String name, String laboratory);

    boolean existsByNameIgnoreCaseAndLaboratoryIgnoreCaseAndIdNot(String name, String laboratory, UUID id);

    boolean existsByTypeId(UUID typeId);
    
}
