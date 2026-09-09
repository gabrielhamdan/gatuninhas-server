package org.gatuninhas.api.repository;

import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.springframework.data.jpa.repository.JpaRepository;

public interface KittyRepository extends JpaRepository<Kitty, UUID>{

}
