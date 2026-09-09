package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.Kitty;

public record ListKittiesResponse(
			UUID id,
			String name
		) {
	
	public ListKittiesResponse(Kitty kitty) {
		this(kitty.getId(), kitty.getName());
	}

}
