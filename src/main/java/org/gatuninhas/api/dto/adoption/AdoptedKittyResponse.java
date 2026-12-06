package org.gatuninhas.api.dto.adoption;

import java.util.UUID;

public record AdoptedKittyResponse(UUID id, String name, boolean adopted) {
}
