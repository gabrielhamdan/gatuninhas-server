package org.gatuninhas.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.model.KittyStatus;
import org.gatuninhas.api.model.Sex;
import org.gatuninhas.api.util.WebUtil;

public record KittyDetailResponse(
		UUID id, 
		String name, 
		KittyStatus status,
		Sex sex, 
		LocalDate neuteredDate,
		KittyDob dob,
		KittyCoatDetailResponse coat,
		String profileImage, 
		List<String> images, 
		String intakeNotes, 
		String temperament,
		String observations,
		KittyPersonalityReqRes personality,
		Instant createdAt,
		Instant lastModified
	) {
	
	public KittyDetailResponse(Kitty kitty) {
		this(
			kitty.getId(), 
			kitty.getName(),
			kitty.getStatus(),
			kitty.getSex(),
			kitty.getNeuteredDate(),
			KittyDob.of(kitty.getBirthDate()),
			KittyCoatDetailResponse.of(kitty.getCoat()),
			toImageUrl(kitty.getProfileImage()),
					kitty.getKittyImages().stream()
		            .map(img -> toImageUrl(img))
		            .filter(url -> !url.equals(toImageUrl(kitty.getProfileImage())))
		            .toList(),
			kitty.getIntakeNotes(),
			kitty.getTemperament(),
			kitty.getObservations(),
			KittyPersonalityReqRes.of(kitty),
			kitty.getCreatedAt(),
			kitty.getLastModified()
		);
	}
	
	private static String toImageUrl(KittyImage image) {
	    return image != null
	        ? WebUtil.toServerUrl("kitty-images", String.format("%s.%s", image.getId(), image.getExt())).toString()
	        : null;
	}

}
