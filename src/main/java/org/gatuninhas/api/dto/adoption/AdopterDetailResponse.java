package org.gatuninhas.api.dto.adoption;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Adopter;
import org.gatuninhas.api.model.Adoption;
import org.gatuninhas.api.model.KittyStatus;

public record AdopterDetailResponse(
		UUID id,
		String name,
		LocalDate birthDate,
		String phone,
		String address,
		String instagram,
		String cpf,
		String email,
		String profession,
		List<AdoptedKittyResponse> kitties) {

	public static AdopterDetailResponse of(Adopter adopter, List<Adoption> activeAdoptions) {
		return new AdopterDetailResponse(adopter.getId(), adopter.getName(), adopter.getBirthDate(), adopter.getPhone(),
				adopter.getAddress(), adopter.getInstagram(), adopter.getCpf(), adopter.getEmail(), adopter.getProfession(),
				activeAdoptions.stream()
						.map(a -> new AdoptedKittyResponse(a.getKitty().getId(), a.getKitty().getName(), a.getKitty().getStatus().equals(KittyStatus.ADOPTED)))
						.toList());
	}
}
