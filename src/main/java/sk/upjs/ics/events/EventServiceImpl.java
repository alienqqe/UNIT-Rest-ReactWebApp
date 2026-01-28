package sk.upjs.ics.events;

import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.courseenrollments.CourseEnrollmentDao;
import sk.upjs.ics.courseenrollments.CourseWithGrade;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.eventregistration.EventRegistrationDao;
import sk.upjs.ics.eventregistration.RegistrationStatus;
import sk.upjs.ics.yearenrollments.YearEnrollment;
import sk.upjs.ics.yearenrollments.YearEnrollmentDao;

import org.springframework.dao.DataAccessException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class EventServiceImpl implements EventService {
    private final EventDao eventDao = Factory.INSTANCE.getEventDao();
    private final YearEnrollmentDao yearEnrollmentDao = Factory.INSTANCE.getYearEnrollmentDao();
    private final CourseEnrollmentDao courseEnrollmentDao = Factory.INSTANCE.getCourseEnrollmentDao();
    private final EventRegistrationDao eventRegistrationDao = Factory.INSTANCE.getEventRegistrationDao();

    private final CalendarService calendarService = Factory.INSTANCE.getCalendarService();

    @Override
    public List<Event> listEventsForUserAtDate(long userId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is null");
        }

        List<Event> events = eventDao.findByUserIdAndDateBetween(userId, date, date);
        events.sort(Comparator.comparing(Event::date).thenComparing(Event::startsAt));
        return eventDao.findByUserIdAndDateBetween(userId, date, date)
                .stream()
                .sorted(Comparator.comparing(Event::date).thenComparing(Event::startsAt))
                .toList();
    }

    @Override
    public Map<EventCategory, List<Event>> listEventsByCategoryForUserAtDate(long userId, LocalDate date) {
        return listEventsForUserAtDate(userId, date)
                .stream()
                .collect(Collectors.groupingBy(Event::category));
    }

    @Override
    public List<Event> listEventsForUserAtDateAndCategory(long userId, LocalDate date, EventCategory category) {
        if (date == null) {
            throw new IllegalArgumentException("Date is null");
        }

        return eventDao.findByUserIdAndDateBetweenAndCategory(userId, date, date, category)
                .stream()
                .sorted(Comparator.comparing(Event::date).thenComparing(Event::startsAt))
                .toList();
    }

    @Override
    public List<Event> listTodayEventsForUser(long userId) {
        return listEventsForUserAtDate(userId, LocalDate.now());
    }

    @Override
    public Map<EventCategory, List<Event>> listTodayEventsByCategoryForUser(long userId) {
        return listEventsByCategoryForUserAtDate(userId, LocalDate.now());
    }

    @Override
    public List<Event> listEventsForUserAndCategory(long userId, EventCategory category) {
        return eventDao.findByUserIdAndCategory(userId, category);
    }

    @Override
    public List<Event> listTodayEventsForUserAndCategory(long userId, EventCategory category) {
        return listEventsForUserAtDateAndCategory(userId, LocalDate.now(), category);
    }

    @Override
    public List<Event> listUpcomingEventsForUserAndCategory(long userId, EventCategory eventCategory) {
        return eventDao.findRegisteredByUserIdAndDateBetweenAndCategory(userId, LocalDate.now(), LocalDate.now().plusDays(7), eventCategory)
                .stream()
                .sorted(Comparator.comparing(Event::date).thenComparing(Event::startsAt))
                .toList();
    }

    @Override
    public List<Event> listEventsForUserAndWeekContainsDate(long userId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is null");
        }

        return eventDao.findByUserIdAndWeekContainsDate(userId, date);
    }

    @Override
    public List<Event> listTermsForStudent(long studentId) {
        YearEnrollment yearEnrollment = yearEnrollmentDao.findByStudentIdAndAcademicYear(studentId, calendarService.getCurrentAcademicYear());
        if (yearEnrollment == null) {
            return null;
        }

        List<CourseWithGrade> coursesWithGrades = courseEnrollmentDao.findCoursesWithGradesByYearEnrollmentId(yearEnrollment.id());
        if (coursesWithGrades == null || coursesWithGrades.isEmpty()) {
            return null;
        }

        Long[] courseIds = coursesWithGrades.stream()
                .map(CourseWithGrade::course)
                .map(Course::id)
                .toArray(Long[]::new);

        return eventDao.findSpecialByCourseIdInAndDateAfter(courseIds, LocalDate.now());
    }

    @Override
    public List<Event> listTermsForStudentOrderByDate(long studentId) {
        return listTermsForStudent(studentId).stream()
                .sorted(Comparator.comparing(Event::date).thenComparing(Event::startsAt))
                .toList();
    }

    @Override
    public Map<Long, Integer> getRegisteredCountByEventIn(List<Long> specialEventIds) {
        if (specialEventIds == null) {
            throw new IllegalArgumentException("Special event ids is null");
        }
        if (specialEventIds.isEmpty()) {
            return new HashMap<>();
        }

        return eventRegistrationDao.countRegisteredByEventIdIn(specialEventIds.toArray(Long[]::new));
    }

    @Override
    public Map<Long, RegistrationStatus> getRegistrationStatusByEventInForUser(List<Long> eventIds, long userId) {
        if (eventIds == null) {
            throw new IllegalArgumentException("Event ids is null");
        }
        if (eventIds.isEmpty()) {
            return new HashMap<>();
        }

        return eventRegistrationDao.getRegistrationStatusByEventIdInAndUserId(eventIds.toArray(Long[]::new), userId);
    }

    @Override
    public void registerStudentToSpecialEvent(long eventId, long studentId) {
        if (studentId <= 0) {
            throw new IllegalArgumentException("Student id is invalid");
        }

        Event event = eventDao.findById(eventId);
        RegistrationStatus existingStatus = null;
        try {
            existingStatus = eventRegistrationDao.getRegistrationStatus(eventId, studentId);
        } catch (DataAccessException ignored) {
        }
        if (existingStatus != null) {
            throw new IllegalStateException("Student is already registered for this event");
        }

        Map<Long, Integer> counts = eventRegistrationDao.countRegisteredByEventIdIn(new Long[]{eventId});
        int registeredCount = counts.getOrDefault(eventId, 0);

        RegistrationStatus targetStatus = (event.capacity() == null || registeredCount < event.capacity())
                ? RegistrationStatus.REGISTERED
                : RegistrationStatus.WAITLISTED;

        eventRegistrationDao.enrollWithStatus(eventId, studentId, targetStatus);
    }

    @Override
    public void cancelStudentRegistrationFromSpecialEvent(long eventId, long studentId) {
        RegistrationStatus currentStatus;
        try {
            currentStatus = eventRegistrationDao.getRegistrationStatus(eventId, studentId);
        } catch (DataAccessException e) {
            return;
        }

        eventRegistrationDao.unenroll(eventId, studentId);

        if (!RegistrationStatus.REGISTERED.equals(currentStatus)) {
            return;
        }

        Event event = eventDao.findById(eventId);
        Map<Long, Integer> counts = eventRegistrationDao.countRegisteredByEventIdIn(new Long[]{eventId});
        int registeredCount = counts.getOrDefault(eventId, 0);

        if (event.capacity() != null && registeredCount >= event.capacity()) {
            return;
        }

        Long nextWaitlistedUserId = eventRegistrationDao.findNextWaitlistedUserId(eventId);
        if (nextWaitlistedUserId != null) {
            eventRegistrationDao.setRegistrationStatus(RegistrationStatus.REGISTERED, eventId, nextWaitlistedUserId);
        }
    }
}
