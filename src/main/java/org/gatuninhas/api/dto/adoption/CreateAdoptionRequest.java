package org.gatuninhas.api.dto.adoption;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record CreateAdoptionRequest(
		@NotNull UUID kittyId,
		@NotNull UUID adopterId,
		@NotNull @PastOrPresent LocalDate adoptionDate) {
}
