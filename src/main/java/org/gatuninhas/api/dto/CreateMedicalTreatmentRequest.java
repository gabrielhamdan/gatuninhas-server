package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMedicalTreatmentRequest(
			@NotNull UUID historyId,
			@NotBlank String description, 
			LocalDate startDate, 
			LocalDate endDate
		) {

}
