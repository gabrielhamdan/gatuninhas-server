package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.MedicalCondition;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicalConditionRepository extends JpaRepository<MedicalCondition, UUID> {

}
