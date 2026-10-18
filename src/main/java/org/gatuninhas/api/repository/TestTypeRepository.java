package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.TestType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestTypeRepository extends JpaRepository<TestType, UUID> {

	boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);

}
