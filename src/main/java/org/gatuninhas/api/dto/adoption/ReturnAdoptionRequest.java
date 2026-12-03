package org.gatuninhas.api.dto.adoption;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record ReturnAdoptionRequest(
		@NotNull @PastOrPresent LocalDate returnDate,
		String returnReason) {
}
