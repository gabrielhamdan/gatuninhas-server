package org.gatuninhas.api.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Embeddable
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KittyBirthDate {
	
	@Enumerated(EnumType.STRING)
    @Column(name = "birth_date_precision", nullable = false)
    private BirthDatePrecision precision;

    @Column(name = "birth_date")
    private LocalDate date;

}
