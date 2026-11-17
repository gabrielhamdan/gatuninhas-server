package org.gatuninhas.api.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.model.MedicalPrescription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MedicalPrescriptionRepository extends JpaRepository<MedicalPrescription, UUID> {

	boolean existsByMedicationId(UUID id);

	boolean existsByPreviousPrescriptionId(UUID previousId);
	
	boolean existsByPreviousPrescriptionIdAndIdNot(UUID previousPrescriptionId, UUID id);

	@Query("""
	        select p from MedicalPrescription p
	        where p.clinicalHistory.id = :historyId
	          and p.boosterDate is not null
	          and (not exists (select 1 from MedicalPrescription n where n.previousPrescription = p)
	               or exists (select 1 from MedicalPrescription n where n.previousPrescription = p and n.id = :editingId))
	        order by p.startDate desc
	        """)
	List<MedicalPrescription> findBoosterCandidates(@Param("historyId") UUID historyId, @Param("editingId") UUID editingId);
	
	@EntityGraph(attributePaths = {"medication", "medication.type", "clinicalHistory.kitty"})
	@Query("""
	        select p from MedicalPrescription p
	        where p.boosterDate < :today
	          and p.clinicalHistory.kitty.status not in :excluded
	          and not exists (select 1 from MedicalPrescription n where n.previousPrescription = p)
	        """)
	Page<MedicalPrescription> findOverdueBoosters(@Param("today") LocalDate today,
	                                              @Param("excluded") Collection<KittyStatus> excluded,
	                                              Pageable pageable);
	
}
