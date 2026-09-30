package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.KittyCoat;

public record KittyCoatDetailResponse(Long id, String type) {
	
	public KittyCoatDetailResponse(KittyCoat coat) {
		this(coat.getId(), coat.getType());
	}

	public static KittyCoatDetailResponse of(KittyCoat coat) {
		return new KittyCoatDetailResponse(coat);
	}

}
