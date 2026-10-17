package org.gatuninhas.api.util;

import java.time.Duration;

public final class DurationFormatter {

    private DurationFormatter() {}

    public static String humanize(Duration duration) {
        long minutes = duration.toMinutes();

        if (minutes % (24 * 60) == 0) {
            long days = minutes / (24 * 60);
            return days + (days == 1 ? " dia" : " dias");
        }
        if (minutes % 60 == 0) {
            long hours = minutes / 60;
            return hours + (hours == 1 ? " hora" : " horas");
        }
        return minutes + (minutes == 1 ? " minuto" : " minutos");
    }
}
