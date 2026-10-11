package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.KittyPersonality;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyPersonalityRepository extends JpaRepository<KittyPersonality, UUID> {

}
