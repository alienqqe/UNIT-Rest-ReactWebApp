package sk.upjs.ics.attendances;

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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresAttendanceDaoTest extends TestContainers {
    private PostgresAttendanceDao dao;
    private JdbcOperations jdbcOperations;

    @BeforeEach
    void setUp() {
        jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresAttendanceDao(jdbcOperations);
    }

    @Test
    void isAttended() {
        assertTrue(dao.isAttended(2L, 1L));
        assertFalse(dao.isAttended(1L, 1L));
    }

    @Test
    void attendAndUnattend() {
        Event event = createSpecialEvent(LocalDate.parse("2025-12-21"));

        assertFalse(dao.isAttended(event.id(), 3L));

        dao.attend(event.id(), 3L);
        assertTrue(dao.isAttended(event.id(), 3L));

        dao.unattend(event.id(), 3L);
        assertFalse(dao.isAttended(event.id(), 3L));
    }

    @Test
    void findStudentsByEventId() {
        var students = dao.findStudentsByEventId(2L).stream()
                .sorted(Comparator.comparingLong(User::id))
                .toList();

        assertEquals(1, students.size());
        assertEquals(1L, students.getFirst().id());
    }

    @Test
    void findEventsByStudentId() {
        var events = dao.findEventsByStudentId(1L).stream()
                .sorted(Comparator.comparingLong(Event::id))
                .toList();

        assertEquals(2, events.size());

        Event event2 = events.getFirst();
        assertEquals(2L, event2.id());
        assertNotNull(event2.cls());
        assertEquals(LocalDate.parse("2025-11-24"), event2.date());
        assertEquals(EventType.PRACTICE, event2.type());

        Event event3 = events.get(1);
        assertEquals(3L, event3.id());
        assertNull(event3.cls());
        assertEquals(EventType.EXAM, event3.type());
        assertEquals(LocalDate.parse("2025-12-12"), event3.date());
        assertEquals(LocalTime.parse("09:00"), event3.startsAt());
        assertEquals(LocalTime.parse("13:00"), event3.endsAt());
        assertNotNull(event3.course());
        assertEquals(1L, event3.course().id());
        assertNotNull(event3.room());
        assertEquals(1L, event3.room().id());
    }

    private Event createSpecialEvent(LocalDate date) {
        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, Map.of(), Map.of());
        Room room = new Room(1L, "LAB-A1", "5 Oak Avenue, Ground floor", 60);
        Event event = new Event(null, course, null, room, date, LocalTime.parse("08:00"), LocalTime.parse("09:30"), EventType.EXAM, false, "Helper attendance event", 30);
        return new PostgresEventDao(jdbcOperations).create(event);
    }
}
