package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.Adopter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdopterRepository extends JpaRepository<Adopter, UUID> {
	
	boolean existsByCpf(String cpf);

	boolean existsByCpfAndIdNot(String cpf, UUID id);

	Page<Adopter> findByNameContainingIgnoreCase(String name, Pageable pageable);

	Page<Adopter> findByNameContainingIgnoreCaseOrCpfContaining(String name, String cpf, Pageable pageable);

}
