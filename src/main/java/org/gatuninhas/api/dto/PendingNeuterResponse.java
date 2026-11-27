package org.gatuninhas.api.dto;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.gatuninhas.api.model.BirthDatePrecision;
import org.gatuninhas.api.model.Kitty;

public record PendingNeuterResponse(
        UUID kittyId,
        String name,
        LocalDate birthDate,
        BirthDatePrecision precision,
        long ageInMonths) {

    public static PendingNeuterResponse of(Kitty kitty) {
        var birth = kitty.getBirthDate();
        return new PendingNeuterResponse(kitty.getId(), kitty.getName(), birth.getDate(), birth.getPrecision(),
                ChronoUnit.MONTHS.between(birth.getDate(), LocalDate.now()));
    }
}
