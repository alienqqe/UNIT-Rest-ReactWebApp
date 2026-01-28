package sk.upjs.ics.calendar;

import sk.upjs.ics.courses.Semester;

public record Week(
        Semester semester,
        int weekNumber
) {
}
