package sk.upjs.ics.events;

import sk.upjs.ics.courses.Course;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface EventDao {
    Event create(Event event);

    void createAll(Collection<Event> events);

    List<Event> findAll();

    Event findById(long id);

    List<Event> findByUserIdAndCategory(long userId, EventCategory category);

    List<Event> findByUserIdAndDateBetween(long userId, LocalDate fromDate, LocalDate toDate);

    List<Event> findByUserIdAndDateBetweenAndCategory(long userId, LocalDate fromDate, LocalDate toDate, EventCategory category);

    List<Event> findRegisteredByUserIdAndDateBetweenAndCategory(long userId, LocalDate fromDate, LocalDate toDate, EventCategory category);

    List<Event> findByUserIdAndWeekContainsDate(long userId, LocalDate date);

    List<Event> findSpecialByCourseIdInAndDateAfter(Long[] courseIds, LocalDate date);

    Event update(Event event);

    void delete(long id);

    void deleteByClassId(long classId);
}
