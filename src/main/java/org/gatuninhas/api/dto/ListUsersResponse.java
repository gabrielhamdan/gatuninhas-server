package org.gatuninhas.api.dto;

import java.util.UUID;

import org.gatuninhas.api.model.User;

public record ListUsersResponse(
			UUID id,
			String name,
			boolean enabled
		) {

	public ListUsersResponse(User user) {
		this(user.getId(), user.getName(), user.isEnabled());
	}
	
}
