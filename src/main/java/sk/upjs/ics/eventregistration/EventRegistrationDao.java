package sk.upjs.ics.eventregistration;

import sk.upjs.ics.events.Event;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EventRegistrationDao {
    void enrollWithStatus(long eventId, long userId, RegistrationStatus status);

    List<User> findRegisteredUsersByEventIdAndRole(long eventId, Role role);

    List<Event> findEventsByUserIdAndStatus(long studentId, RegistrationStatus status);

    Long findNextWaitlistedUserId(long eventId);

    int getPositionInLine(long studentId, long eventId);

    RegistrationStatus getRegistrationStatus(long eventId, long userId);

    Map<Long, Integer> countRegisteredByEventIdIn(Long[] eventIds);

    void setRegistrationStatus(RegistrationStatus status, long eventId, long userId);

    void unenroll(long eventId, long userId);

    void unenrollByUserIdCourseIdAndInterval(long userId, long courseId, LocalDate from, LocalDate to);

    Map<Long, RegistrationStatus> getRegistrationStatusByEventIdInAndUserId(Long[] eventIds, long userId);
}
