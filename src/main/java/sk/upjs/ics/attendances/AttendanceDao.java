package sk.upjs.ics.attendances;

import sk.upjs.ics.events.Event;
import sk.upjs.ics.users.User;

import java.util.List;
import java.util.Map;

public interface AttendanceDao {
    void attend(long eventId, long studentId);

    boolean isAttended(long eventId, long studentId);

    List<User> findStudentsByEventId(long eventId);

    List<Event> findEventsByStudentId(long studentId);

    Map<Long, Integer> countAbsencesByUserIdAndClassIdIn(long userId, Long[] array);

    void unattend(long eventId, long studentId);
}
