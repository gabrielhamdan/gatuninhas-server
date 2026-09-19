package org.gatuninhas.api.dto;

import java.time.Instant;

import org.gatuninhas.api.model.User;
import org.gatuninhas.api.model.UserRole;

public record UserDetail(String name, String email, UserRole role, boolean enabled, Instant createdAt) {
	public static UserDetail of(User user) {
        return new UserDetail(user.getName(), user.getEmail(), user.getRole(), user.isEnabled(), user.getCreatedAt());
    }
}
