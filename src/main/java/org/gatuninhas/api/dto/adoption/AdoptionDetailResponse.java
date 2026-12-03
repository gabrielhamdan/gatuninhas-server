package org.gatuninhas.api.dto.adoption;

import java.time.LocalDate;
import java.util.UUID;

import org.gatuninhas.api.model.Adoption;

public record AdoptionDetailResponse(
		UUID id,
		UUID kittyId,
		String kittyName,
		UUID adopterId,
		String adopterName,
		LocalDate adoptionDate,
		LocalDate returnDate,
		String returnReason) {

	public AdoptionDetailResponse(Adoption adoption) {
		this(adoption.getId(), adoption.getKitty().getId(), adoption.getKitty().getName(),
				adoption.getAdopter().getId(), adoption.getAdopter().getName(),
				adoption.getAdoptionDate(), adoption.getReturnDate(), adoption.getReturnReason());
	}

	public static AdoptionDetailResponse of(Adoption adoption) {
		return new AdoptionDetailResponse(adoption);
	}
}
