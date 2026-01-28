package sk.upjs.ics.calendar;

import sk.upjs.ics.courses.Semester;

import java.time.LocalDate;
import java.util.EnumMap;

public interface CalendarService {
    LocalDate getSemesterStart(Semester semester);

    LocalDate getSemesterEnd(Semester semester);

    Semester getCurrentSemester();

    Integer getAcademicWeek(LocalDate date);

    Integer getCurrentAcademicWeek();

    short getCurrentAcademicYear();

    EnumMap<Semester, Boolean> canEditEnrollment();
}
