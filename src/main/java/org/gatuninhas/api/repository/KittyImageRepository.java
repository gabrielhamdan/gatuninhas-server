package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.KittyImage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyImageRepository extends JpaRepository<KittyImage, UUID> {

}
