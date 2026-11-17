package org.gatuninhas.api.dto;

import java.time.Instant;
import java.util.UUID;

import org.gatuninhas.api.model.Kitty;
import org.gatuninhas.api.model.KittyStatus;

public record ListKittiesResponse(
			UUID id,
			String name,
			KittyStatus status,
			Instant createdAt,
			Instant lastModified
		) {
	
	public ListKittiesResponse(Kitty kitty) {
		this(kitty.getId(), kitty.getName(), kitty.getStatus(), kitty.getCreatedAt(), kitty.getLastModified());
	}

}
