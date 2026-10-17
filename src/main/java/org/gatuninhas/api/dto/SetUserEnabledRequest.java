package org.gatuninhas.api.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record SetUserEnabledRequest(@NotNull UUID id, @NotNull boolean enabled) {

}
