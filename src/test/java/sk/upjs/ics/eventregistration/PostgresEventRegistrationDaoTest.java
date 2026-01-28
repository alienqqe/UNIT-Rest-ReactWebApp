package sk.upjs.ics.eventregistration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventType;
import sk.upjs.ics.events.PostgresEventDao;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.users.User;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresEventRegistrationDaoTest extends TestContainers {
    private PostgresEventRegistrationDao dao;
    private JdbcOperations jdbcOperations;

    @BeforeEach
    void setUp() {
        jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresEventRegistrationDao(jdbcOperations);
    }

    @Test
    void enrollWithStatusAndUnenroll() {
        Event event = createSpecialEvent(LocalDate.parse("2025-12-21"));

        assertThrows(IllegalArgumentException.class, () -> dao.enrollWithStatus(event.id(), 1L, null));

        dao.enrollWithStatus(event.id(), 3L, RegistrationStatus.WAITLISTED);

        assertEquals(RegistrationStatus.WAITLISTED, dao.getRegistrationStatus(event.id(), 3L));

        dao.unenroll(event.id(), 3L);

        assertThrows(Exception.class, () -> dao.getRegistrationStatus(event.id(), 3L));
    }

//    @Test
//    void findRegisteredStudentsByEventId() {
//        var students = dao.findRegisteredStudentsByEventId(3L).stream()
//                .sorted(Comparator.comparingLong(User::id))
//                .map(User::id)
//                .toList();
//
//        assertEquals(List.of(1L, 2L), students);
//    }

    @Test
    void findEventsByUserIdAndStatus() {
        assertThrows(IllegalArgumentException.class, () -> dao.findEventsByUserIdAndStatus(1L, null));

        var events = dao.findEventsByUserIdAndStatus(2L, RegistrationStatus.REGISTERED);

        assertFalse(events.isEmpty());
        var got = events.getFirst();
        assertEquals(3L, got.id());
        assertNull(got.cls());
        assertEquals(EventType.EXAM, got.type());
        assertEquals(LocalDate.parse("2025-12-12"), got.date());
        assertEquals(LocalTime.parse("09:00"), got.startsAt());
        assertEquals(LocalTime.parse("13:00"), got.endsAt());
        assertEquals(1L, got.course().id());
        assertEquals(1L, got.room().id());
    }

    @Test
    void getPositionInLine() {
        Event event = createSpecialEvent(LocalDate.parse("2025-12-23"));

        dao.enrollWithStatus(event.id(), 1L, RegistrationStatus.WAITLISTED);
        dao.enrollWithStatus(event.id(), 3L, RegistrationStatus.WAITLISTED);

        updateRegisteredAt(event.id(), 1L, LocalDateTime.parse("2025-12-10T09:00:00"));
        updateRegisteredAt(event.id(), 3L, LocalDateTime.parse("2025-12-10T10:00:00"));

        assertEquals(1, dao.getPositionInLine(1L, event.id()));
        assertEquals(2, dao.getPositionInLine(3L, event.id()));
    }

    @Test
    void unenroll() {
        Event event = createSpecialEvent(LocalDate.parse("2025-12-24"));
        dao.enrollWithStatus(event.id(), 1L, RegistrationStatus.REGISTERED);

        dao.unenroll(event.id(), 1L);

        assertThrows(Exception.class, () -> dao.getRegistrationStatus(event.id(), 1L));
    }

    private Event createSpecialEvent(LocalDate date) {
        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, Map.of(), Map.of());
        Room room = new Room(1L, "LAB-A1", "5 Oak Avenue, Ground floor", 60);
        Event event = new Event(null, course, null, room, date, LocalTime.parse("08:00"), LocalTime.parse("09:30"), EventType.EXAM, false, "Helper event", 25);
        return new PostgresEventDao(jdbcOperations).create(event);
    }

    private void updateRegisteredAt(long eventId, long userId, LocalDateTime registeredAt) {
        jdbcOperations.update(
                "UPDATE event_registrations SET registered_at = ? WHERE user_id = ? AND special_event_id = ?",
                Timestamp.valueOf(registeredAt),
                userId,
                eventId
        );
    }
}
