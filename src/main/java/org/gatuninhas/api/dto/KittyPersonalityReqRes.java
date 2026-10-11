package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyPersonality;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record KittyPersonalityReqRes(
			@NotNull UUID id,
			@Min(1) @Max(5) int affection,
			@Min(1) @Max(5) int energy,
			@Min(1) @Max(5) int curiosity,
			@Min(1) @Max(5) int shyness,
			@Min(1) @Max(5) int sleepiness,
			@Min(1) @Max(5) int fear
		) {

	public static KittyPersonalityReqRes of(Kitty kitty) {
		var personality = kitty.getPersonality();
		
		if (personality == null)
			personality = new KittyPersonality();
		
		return new KittyPersonalityReqRes(
					kitty.getId(), 
					personality.getAffection(), 
					personality.getEnergy(),
					personality.getCuriosity(),
					personality.getShyness(),
					personality.getSleepiness(),
					personality.getFear()
				);
	}

}
