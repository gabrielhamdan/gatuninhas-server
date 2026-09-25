package org.gatuninhas.api.dto;

import java.time.LocalDate;

import org.gatuninhas.api.model.BirthDatePrecision;
import org.gatuninhas.api.model.KittyBirthDate;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record KittyDob(LocalDate date, @NotNull BirthDatePrecision precision) {
	
	@AssertTrue(message = "Data de nascimento é obrigatória quando a precisão não for UNKNOWN")
	@com.fasterxml.jackson.annotation.JsonIgnore
	public boolean isBirthDateConsistent() {
	    return precision == BirthDatePrecision.UNKNOWN || date != null;
	}

	public static KittyDob of(KittyBirthDate birthDate) {
		return new KittyDob(birthDate.getDate(), birthDate.getPrecision());
	}

}
