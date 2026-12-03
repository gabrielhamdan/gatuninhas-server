package org.gatuninhas.api.dto;

import org.gatuninhas.api.model.KittyStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateKittyStatusRequest(@NotNull KittyStatus status) {
}
