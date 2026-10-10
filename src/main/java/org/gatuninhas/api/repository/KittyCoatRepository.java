package org.gatuninhas.api.repository;

import java.util.Optional;

import org.gatuninhas.api.model.KittyCoat;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyCoatRepository extends JpaRepository<KittyCoat, Long> {
	
	Optional<KittyCoat> findByType(String type);
	
	Page<KittyCoat> findByTypeContainingIgnoreCase(String type, Pageable pageable);

}
