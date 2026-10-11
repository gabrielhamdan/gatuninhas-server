package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyImage;
import org.gatuninhas.api.model.KittyPersonality;
import org.gatuninhas.api.model.Sex;
import org.gatuninhas.api.util.WebUtil;

public record KittyDetailResponse(
		UUID id, 
		String name, 
		Sex sex, 
		KittyDob dob,
		KittyCoatDetailResponse coat,
		String profileImage, 
		List<String> images, 
		String intakeNotes, 
		String temperament,
		String observations,
		KittyPersonalityReqRes personality
	) {
	
	public KittyDetailResponse(Kitty kitty) {
		this(
			kitty.getId(), 
			kitty.getName(),
			kitty.getSex(),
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
			KittyPersonalityReqRes.of(kitty)
		);
	}
	
	private static String toImageUrl(KittyImage image) {
	    return image != null
	        ? WebUtil.toServerUrl("kitty-images", String.format("%s.%s", image.getId(), image.getExt())).toString()
	        : null;
	}

}
