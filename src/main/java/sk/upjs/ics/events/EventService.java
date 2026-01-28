package sk.upjs.ics.events;

import sk.upjs.ics.eventregistration.RegistrationStatus;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EventService {
    List<Event> listEventsForUserAtDate(long userId, LocalDate date);

    Map<EventCategory, List<Event>> listEventsByCategoryForUserAtDate(long userId, LocalDate date);

    List<Event> listEventsForUserAtDateAndCategory(long userId, LocalDate date, EventCategory category);

    List<Event> listTodayEventsForUser(long userId);

    Map<EventCategory, List<Event>> listTodayEventsByCategoryForUser(long userId);

    List<Event> listEventsForUserAndCategory(long userId, EventCategory category);

    List<Event> listTodayEventsForUserAndCategory(long userId, EventCategory category);

    List<Event> listUpcomingEventsForUserAndCategory(long userId, EventCategory eventCategory);

    List<Event> listEventsForUserAndWeekContainsDate(long userId, LocalDate date);

    List<Event> listTermsForStudent(long studentId);

    List<Event> listTermsForStudentOrderByDate(long studentId);

    Map<Long, Integer> getRegisteredCountByEventIn(List<Long> specialEventIds);

    Map<Long, RegistrationStatus> getRegistrationStatusByEventInForUser(List<Long> eventIds, long userId);

    void registerStudentToSpecialEvent(long eventId, long studentId);

    void cancelStudentRegistrationFromSpecialEvent(long eventId, long studentId);
}
