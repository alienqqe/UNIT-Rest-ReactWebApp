package sk.upjs.ics.ui.dashboard;

import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.events.Event;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

public record DashboardData(
    int week,
    Semester semester,
    DayOfWeek dayOfWeek,
    LocalDate date,
    List<DashboardClassRow> todayClasses,
    List<Event> upcomingEvents
){
}