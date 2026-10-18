package org.gatuninhas.api.dto;

import java.time.Instant;
import java.util.UUID;

import org.gatuninhas.api.model.User;
import org.gatuninhas.api.model.UserRole;

public record UserDetail(UUID id, String name, String email, UserRole role, boolean enabled, Instant createdAt) {
	public static UserDetail of(User user) {
        return new UserDetail(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.isEnabled(), user.getCreatedAt());
    }
}
