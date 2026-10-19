package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.MedicalPrescription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalPrescriptionRepository extends JpaRepository<MedicalPrescription, UUID> {

	boolean existsByMedicationId(UUID id);
}
