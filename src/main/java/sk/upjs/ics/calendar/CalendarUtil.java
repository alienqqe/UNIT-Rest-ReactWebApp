package sk.upjs.ics.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.TemporalAdjusters;

public class CalendarUtil {
    public static LocalDate toMonday(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    public static Interval getAcademicYearInterval(short academicYear) {
        LocalDate from = LocalDate.of(academicYear, Month.SEPTEMBER, 1);
        LocalDate to = LocalDate.of(academicYear + 1, Month.AUGUST, 31);
        return new Interval(from, to);
    }
}
