package sk.upjs.ics.events;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.rooms.Room;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresEventDaoTest extends TestContainers {
    private PostgresEventDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresEventDao(jdbcOperations);
    }

    @Test
    void createClassEvent() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        Class cls = new Class(
                3L,
                new Course(1L, "Algorithms and Data Structures", "ADS", 7, Semester.SUMMER, Completion.ASSESSMENT, Map.of(), Map.of()),
                new Room(2L, "STU-102", "12 Maple Street, 1st floor", 60),
                ClassType.LECTURE,
                DayOfWeek.SATURDAY,
                LocalTime.parse("07:00"),
                LocalTime.parse("08:30"),
                LocalDate.parse("2025-09-15"),
                LocalDate.parse("2025-12-19"),
                "Weekend class :(",
                null
        );

        Event eventWithId = new Event(10L, null, cls, null, LocalDate.parse("2025-12-01"), LocalTime.parse("07:00"), LocalTime.parse("08:30"), EventType.LECTURE, false, null, null);
        assertThrows(IllegalArgumentException.class, () -> dao.create(eventWithId));

        Event event = new Event(null, null, cls, null, LocalDate.parse("2025-12-01"), LocalTime.parse("07:00"), LocalTime.parse("08:30"), EventType.LECTURE, true, null, null);

        var got = dao.create(event);

        assertNotNull(got.id());
        assertEquals(3L, got.cls().id());
        assertEquals(LocalDate.parse("2025-12-01"), got.date());
        assertTrue(got.canceled());
        assertEquals(LocalTime.parse("07:00"), got.startsAt());
        assertEquals(LocalTime.parse("08:30"), got.endsAt());
        assertEquals(EventType.LECTURE, got.type());
        assertEquals(1L, got.course().id());
        assertEquals(2L, got.room().id());
    }

    @Test
    void createSpecialEvent() {
        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, Map.of(), Map.of());
        Room room = new Room(2L, "STU-102", "12 Maple Street, 1st floor", 60);

        Event event = new Event(null, course, null, room, LocalDate.parse("2025-12-20"), LocalTime.parse("10:00"), LocalTime.parse("11:30"), EventType.EXAM, false, "Extra exam", 50);

        var got = dao.create(event);

        assertNotNull(got.id());
        assertNull(got.cls());
        assertEquals(course.id(), got.course().id());
        assertEquals(room.id(), got.room().id());
        assertEquals(LocalDate.parse("2025-12-20"), got.date());
        assertEquals(LocalTime.parse("10:00"), got.startsAt());
        assertEquals(LocalTime.parse("11:30"), got.endsAt());
        assertEquals(EventType.EXAM, got.type());
        assertEquals("Extra exam", got.description());
        assertEquals(50, got.capacity());
    }

    @Test
    void findAll() {
        List<Event> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(Event::id))
                .toList();

        assertEquals(3, got.size());

        assertEquals(1L, got.get(0).id());
        assertNotNull(got.get(0).cls());
        assertEquals(1L, got.get(0).cls().id());
        assertEquals(LocalDate.parse("2025-11-27"), got.get(0).date());
        assertEquals(LocalTime.parse("15:20"), got.get(0).startsAt());
        assertEquals(LocalTime.parse("16:50"), got.get(0).endsAt());
        assertEquals(EventType.LECTURE, got.get(0).type());
        assertFalse(got.get(0).canceled());
        assertEquals(1L, got.get(0).course().id());
        assertEquals(1L, got.get(0).room().id());

        assertEquals(2L, got.get(1).id());
        assertNotNull(got.get(1).cls());
        assertEquals(2L, got.get(1).cls().id());
        assertEquals(LocalDate.parse("2025-11-24"), got.get(1).date());
        assertEquals(LocalTime.parse("11:40"), got.get(1).startsAt());
        assertEquals(LocalTime.parse("13:55"), got.get(1).endsAt());
        assertEquals(EventType.PRACTICE, got.get(1).type());
        assertFalse(got.get(1).canceled());
        assertEquals(1L, got.get(1).course().id());
        assertEquals(2L, got.get(1).room().id());

        assertEquals(3L, got.get(2).id());
        assertNull(got.get(2).cls());
        assertEquals(LocalDate.parse("2025-12-12"), got.get(2).date());
        assertEquals(LocalTime.parse("09:00"), got.get(2).startsAt());
        assertEquals(LocalTime.parse("13:00"), got.get(2).endsAt());
        assertEquals(EventType.EXAM, got.get(2).type());
        assertFalse(got.get(2).canceled());
        assertEquals(1L, got.get(2).course().id());
        assertEquals(1L, got.get(2).room().id());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(2L);
        assertEquals(2L, got.id());
        assertNotNull(got.cls());
        assertEquals(2L, got.cls().id());
        assertEquals(LocalDate.parse("2025-11-24"), got.date());
        assertEquals(EventType.PRACTICE, got.type());
    }

    @Test
    void updateClassEvent() {
        var event = dao.findById(1L);

        var updated = dao.update(event
                .withDate(LocalDate.parse("2025-11-28"))
                .withCanceled(true)
        );

        assertEquals(1L, updated.id());
        assertEquals(LocalDate.parse("2025-11-28"), updated.date());
        assertTrue(updated.canceled());
        assertNotNull(updated.cls());
        assertEquals(1L, updated.cls().id());
        assertEquals(EventType.LECTURE, updated.type());
    }

    @Test
    void updateSpecialEvent() {
        var event = dao.findById(3L);

        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, Map.of(), Map.of());
        Room room = new Room(2L, "STU-102", "12 Maple Street, 1st floor", 60);

        var updated = dao.update(event
                .withCourse(course)
                .withRoom(room)
                .withDate(LocalDate.parse("2025-12-13"))
                .withStartsAt(LocalTime.parse("10:00"))
                .withEndsAt(LocalTime.parse("12:00"))
                .withDescription("Rescheduled exam")
                .withCapacity(40)
                .withCanceled(true)
        );

        assertEquals(3L, updated.id());
        assertNull(updated.cls());
        assertEquals(LocalDate.parse("2025-12-13"), updated.date());
        assertEquals(LocalTime.parse("10:00"), updated.startsAt());
        assertEquals(LocalTime.parse("12:00"), updated.endsAt());
        assertEquals(EventType.EXAM, updated.type());
        assertTrue(updated.canceled());
        assertEquals("Rescheduled exam", updated.description());
        assertEquals(40, updated.capacity());
        assertEquals(course.id(), updated.course().id());
        assertEquals(room.id(), updated.room().id());
    }

    @Test
    void delete() {
        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, Map.of(), Map.of());
        Room room = new Room(1L, "LAB-A1", "5 Oak Avenue, Ground floor", 60);
        var created = dao.create(new Event(null, course, null, room, LocalDate.parse("2025-12-22"), LocalTime.parse("08:00"), LocalTime.parse("10:00"), EventType.EXAM, false, null, null));

        dao.delete(created.id());

        assertThrows(NotFoundException.class, () -> dao.findById(created.id()));
    }
}
