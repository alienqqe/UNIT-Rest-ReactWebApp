package sk.upjs.ics.ui.dashboard;

import sk.upjs.ics.Factory;
import sk.upjs.ics.attendances.AttendanceService;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventCategory;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DashboardServiceImpl implements DashboardService {
    EventService eventService = Factory.INSTANCE.getEventService();
    ClassService classService = Factory.INSTANCE.getClassService();
    AttendanceService attendanceService = Factory.INSTANCE.getAttendanceService();
    CalendarService calendarService = Factory.INSTANCE.getCalendarService();

    @Override
    public DashboardData getDashboardForUser(Long userId) {
        List<Event> classEvents = eventService.listTodayEventsForUserAndCategory(userId, EventCategory.CLASS);
        List<Event> upcomingEvents = eventService.listUpcomingEventsForUserAndCategory(userId, EventCategory.SPECIAL);

        List<Long> classIds = classEvents.stream()
                .map(Event::cls)
                .map(Class::id)
                .distinct()
                .toList();

        Map<Long, List<User>> instructorsByClass = classService.getUsersByClassForRole(classIds, Role.INSTRUCTOR);
        Map<Long, Integer> absenceCountByClass = attendanceService.getAbsenceCountByClassForUser(userId, classIds);

        List<DashboardClassRow> todayClasses = new ArrayList<>();
        for (Event event : classEvents) {
            DashboardClassRow row = new DashboardClassRow(
                    event,
                    instructorsByClass.get(event.cls().id()).getFirst(),
                    absenceCountByClass.get(event.cls().id()),
                    instructorsByClass.get(event.cls().id()).size() > 1
            );
            todayClasses.add(row);
        }

        Integer weekObj = calendarService.getCurrentAcademicWeek();
        int week = weekObj != null ? weekObj : 0;
        Semester semester = calendarService.getCurrentSemester();
        DayOfWeek dayOfWeek = LocalDate.now().getDayOfWeek();
        LocalDate date = LocalDate.now();

        return new DashboardData(week, semester, dayOfWeek, date, todayClasses, upcomingEvents);
    }
}
