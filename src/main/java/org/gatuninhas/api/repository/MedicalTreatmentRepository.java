package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.MedicalTreatment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalTreatmentRepository extends JpaRepository<MedicalTreatment, UUID> {
	
}
