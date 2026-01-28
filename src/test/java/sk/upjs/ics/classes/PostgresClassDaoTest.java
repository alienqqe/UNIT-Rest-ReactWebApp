package sk.upjs.ics.classes;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.rooms.Room;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresClassDaoTest extends TestContainers {
    private PostgresClassDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresClassDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        Map<ClassType, Integer> classHours = new HashMap<>();
        classHours.put(ClassType.LECTURE, 1);
        classHours.put(ClassType.PRACTICE, 1);

        Map<ClassType, Integer> classAbsences = new HashMap<>();

        Course course = new Course(1L, "Algorithms and Data Structures", "ADS", 7, Semester.SUMMER, Completion.ASSESSMENT, classHours, classAbsences);
        Room room = new Room(1L, "LAB-A1", "5 Oak Avenue, Ground floor", 60);

        Class cls = new Class(
                3L,
                course,
                room,
                ClassType.PRACTICE,
                DayOfWeek.WEDNESDAY,
                LocalTime.parse("08:00"),
                LocalTime.parse("09:30"),
                LocalDate.parse("2025-09-15"),
                LocalDate.parse("2025-12-20"),
                "Practice exercise",
                30
        );

        Class finalCls = cls;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalCls));

        cls = cls.withId(null);

        var got = dao.create(cls);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals(ClassType.PRACTICE, got.type());
        assertEquals(DayOfWeek.WEDNESDAY, got.dayOfWeek());
        assertEquals(LocalTime.parse("08:00"), got.startsAt());
        assertEquals(LocalTime.parse("09:30"), got.endsAt());
        assertEquals(LocalDate.parse("2025-09-15"), got.validFrom());
        assertEquals(LocalDate.parse("2025-12-20"), got.validTo());
        assertEquals("Practice exercise", got.description());
        assertEquals(30, got.capacity());
        assertNotNull(got.course());
        assertEquals(1L, got.course().id());
        assertNotNull(got.room());
        assertEquals(1L, got.room().id());
    }

    @Test
    void findAll() {
        List<Class> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(Class::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(3, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals(ClassType.LECTURE, got.get(0).type());
        assertEquals(DayOfWeek.THURSDAY, got.get(0).dayOfWeek());
        assertEquals(LocalTime.parse("15:20"), got.get(0).startsAt());
        assertEquals(LocalTime.parse("16:50"), got.get(0).endsAt());
        assertEquals(LocalDate.parse("2025-09-15"), got.get(0).validFrom());
        assertEquals(LocalDate.parse("2025-12-19"), got.get(0).validTo());
        assertNull(got.get(0).description());
        assertNull(got.get(0).capacity());
        assertNotNull(got.get(0).course());
        assertEquals(1L, got.get(0).course().id());
        assertNotNull(got.get(0).room());
        assertEquals(1L, got.get(0).room().id());

        assertEquals(2L, got.get(1).id());
        assertEquals(ClassType.PRACTICE, got.get(1).type());
        assertEquals(DayOfWeek.MONDAY, got.get(1).dayOfWeek());
        assertEquals(LocalTime.parse("11:40"), got.get(1).startsAt());
        assertEquals(LocalTime.parse("13:55"), got.get(1).endsAt());
        assertEquals(LocalDate.parse("2025-09-15"), got.get(1).validFrom());
        assertEquals(LocalDate.parse("2025-12-19"), got.get(1).validTo());
        assertNull(got.get(1).description());
        assertNull(got.get(1).capacity());
        assertNotNull(got.get(1).course());
        assertEquals(1L, got.get(1).course().id());
        assertNotNull(got.get(1).room());
        assertEquals(2L, got.get(1).room().id());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(2L);
        assertEquals(2L, got.id());
        assertEquals(ClassType.PRACTICE, got.type());
        assertEquals(DayOfWeek.MONDAY, got.dayOfWeek());
        assertEquals(LocalTime.parse("11:40"), got.startsAt());
        assertEquals(LocalTime.parse("13:55"), got.endsAt());
        assertEquals(LocalDate.parse("2025-09-15"), got.validFrom());
        assertEquals(LocalDate.parse("2025-12-19"), got.validTo());
        assertNull(got.description());
        assertNull(got.capacity());
        assertNotNull(got.course());
        assertEquals(1L, got.course().id());
        assertNotNull(got.room());
        assertEquals(2L, got.room().id());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        Map<ClassType, Integer> classHours = new HashMap<>();
        classHours.put(ClassType.LECTURE, 1);
        classHours.put(ClassType.PRACTICE, 2);

        Map<ClassType, Integer> classAbsences = new HashMap<>();
        classAbsences.put(ClassType.PRACTICE, 5);

        Course course = new Course(2L, "Math 101", "MATH101", 5, Semester.WINTER, Completion.EXAM, classHours, classAbsences);
        Room room = new Room(2L, "STU-102", "12 Maple Street, 1st floor", 60);

        Class cls = new Class(
                null,
                course,
                room,
                ClassType.SEMINAR,
                DayOfWeek.FRIDAY,
                LocalTime.parse("10:00"),
                LocalTime.parse("11:30"),
                LocalDate.parse("2025-10-01"),
                LocalDate.parse("2025-12-20"),
                "Updated class",
                40
        );

        Class finalCls = cls;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalCls));

        cls = cls.withId(1L);

        var got = dao.update(cls);
        assertEquals(1L, got.id());
        assertEquals(ClassType.SEMINAR, got.type());
        assertEquals(DayOfWeek.FRIDAY, got.dayOfWeek());
        assertEquals(LocalTime.parse("10:00"), got.startsAt());
        assertEquals(LocalTime.parse("11:30"), got.endsAt());
        assertEquals(LocalDate.parse("2025-10-01"), got.validFrom());
        assertEquals(LocalDate.parse("2025-12-20"), got.validTo());
        assertEquals("Updated class", got.description());
        assertEquals(40, got.capacity());
        assertNotNull(got.course());
        assertEquals(2L, got.course().id());
        assertNotNull(got.room());
        assertEquals(2L, got.room().id());
    }

    @Test
    void delete() {
        dao.delete(3L);
        assertThrows(NotFoundException.class, () -> dao.findById(3L));
    }
}
