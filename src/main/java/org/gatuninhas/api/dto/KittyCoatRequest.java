package org.gatuninhas.api.dto;

import jakarta.validation.constraints.NotBlank;

public record KittyCoatRequest(Long id, @NotBlank String type) {

}
