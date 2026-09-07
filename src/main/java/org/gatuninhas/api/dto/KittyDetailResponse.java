package org.gatuninhas.api.dto;

import java.util.List;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.Sex;
import org.gatuninhas.api.util.WebUtil;

public record KittyDetailResponse(
		UUID id, 
		String name, 
		Sex sex, 
		String profileImage, 
		List<String> images, 
		String intakeNotes, 
		String temperament
	) {
	
	public KittyDetailResponse(Kitty kitty) {
		this(
			kitty.getId(), 
			kitty.getName(),
			kitty.getSex(),
			kitty.getProfileImage() != null ? WebUtil.toServerUrl("kitty-images", String.format("%s.%s", kitty.getProfileImage().getId(), kitty.getProfileImage().getExt())).toString() : null,
			kitty.getKittyImages().stream().map(
					img -> WebUtil.toServerUrl("kitty-images", String.format("%s.%s", img.getId(), img.getExt())).toString()).toList(),
			kitty.getIntakeNotes(),
			kitty.getTemperament()
		);
	}

}
