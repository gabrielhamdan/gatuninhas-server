package org.gatuninhas.api.model;

import java.time.LocalDate;

public enum MedicationRegimen {
	SINGLE_DOSE("dose única"), CONTINUOUS("uso contínuo"), PERIOD("uso periódico");

	public final String DESCRIPTION;

	MedicationRegimen(String description) {
		DESCRIPTION = description;
	}

	public boolean validate(LocalDate start, LocalDate end) {
		return this != PERIOD || (start != null && end != null && !end.isBefore(start));
	}

}
