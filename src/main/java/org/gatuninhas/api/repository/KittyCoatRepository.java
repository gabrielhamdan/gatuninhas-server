package org.gatuninhas.api.repository;

import java.util.Optional;

import org.gatuninhas.api.model.KittyCoat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyCoatRepository extends JpaRepository<KittyCoat, Long> {
	
	Optional<KittyCoat> findByType(String type);

}
