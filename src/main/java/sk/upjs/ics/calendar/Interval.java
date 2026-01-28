package sk.upjs.ics.calendar;

import java.time.LocalDate;

public record Interval(
        LocalDate from,
        LocalDate to
) {
}
