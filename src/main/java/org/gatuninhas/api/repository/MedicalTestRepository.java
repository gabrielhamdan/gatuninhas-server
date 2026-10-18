package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.MedicalTest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalTestRepository extends JpaRepository<MedicalTest, UUID> {

	boolean existsByTestTypeId(UUID id);
}
