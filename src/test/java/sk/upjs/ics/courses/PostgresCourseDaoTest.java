package sk.upjs.ics.courses;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresCourseDaoTest extends TestContainers {
    private PostgresCourseDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresCourseDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        Map<ClassType, Integer> classHours = new HashMap<>();
        classHours.put(ClassType.LECTURE, 1);
        classHours.put(ClassType.PRACTICE, 1);

        Map<ClassType, Integer> classAbsences = new HashMap<>();
        classAbsences.put(ClassType.PRACTICE, 3);

        Course course = new Course(3L, "Databases", "DBS", 5, Semester.WINTER, Completion.EXAM, classHours, classAbsences);

        Course finalCourse = course;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalCourse));

        course = course.withId(null);

        var got = dao.create(course);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals("Databases", got.name());
        assertEquals("DBS", got.code());
        assertEquals(5, got.credits());
        assertEquals(Semester.WINTER, got.semester());
        assertEquals(Completion.EXAM, got.completion());
        assertEquals(classHours, got.classHours());
        assertEquals(classAbsences, got.classAbsences());
    }

    @Test
    void findAll() {
        List<Course> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(Course::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(2, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals("Algorithms and Data Structures", got.get(0).name());
        assertEquals("ADS", got.get(0).code());
        assertEquals(7, got.get(0).credits());
        assertEquals(Semester.SUMMER, got.get(0).semester());
        assertEquals(Completion.ASSESSMENT, got.get(0).completion());
        Map<ClassType, Integer> adsHours = new HashMap<>();
        adsHours.put(ClassType.LECTURE, 1);
        adsHours.put(ClassType.PRACTICE, 1);
        assertEquals(adsHours, got.get(0).classHours());
        Map<ClassType, Integer> adsAbsences = new HashMap<>();
        assertEquals(adsAbsences, got.get(0).classAbsences());

        assertEquals(2L, got.get(1).id());
        assertEquals("Math 101", got.get(1).name());
        assertEquals("MATH101", got.get(1).code());
        assertEquals(5, got.get(1).credits());
        assertEquals(Semester.WINTER, got.get(1).semester());
        assertEquals(Completion.EXAM, got.get(1).completion());
        Map<ClassType, Integer> math101Hours = new HashMap<>();
        math101Hours.put(ClassType.LECTURE, 1);
        math101Hours.put(ClassType.PRACTICE, 2);
        assertEquals(math101Hours, got.get(1).classHours());
        Map<ClassType, Integer> math101Absences = new HashMap<>();
        math101Absences.put(ClassType.PRACTICE, 5);
        assertEquals(math101Absences, got.get(1).classAbsences());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(1L);
        assertEquals(1L, got.id());
        assertEquals("Algorithms and Data Structures", got.name());
        assertEquals("ADS", got.code());
        assertEquals(7, got.credits());
        assertEquals(Semester.SUMMER, got.semester());
        assertEquals(Completion.ASSESSMENT, got.completion());

        Map<ClassType, Integer> adsHours = new HashMap<>();
        adsHours.put(ClassType.LECTURE, 1);
        adsHours.put(ClassType.PRACTICE, 1);
        assertEquals(adsHours, got.classHours());

        Map<ClassType, Integer> adsAbsences = new HashMap<>();
        assertEquals(adsAbsences, got.classAbsences());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        Map<ClassType, Integer> classHours = new HashMap<>();
        classHours.put(ClassType.LECTURE, 1);
        classHours.put(ClassType.PRACTICE, 1);

        Map<ClassType, Integer> classAbsences = new HashMap<>();

        Course course = new Course(null, "Programing 101", "P101", 6, Semester.SUMMER, Completion.EXAM, classHours, classAbsences);

        Course finalCourse = course;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalCourse));

        course = course.withId(1L);

        var got = dao.update(course);
        assertEquals(1L, got.id());
        assertEquals("Programing 101", got.name());
        assertEquals("P101", got.code());
        assertEquals(6, got.credits());
        assertEquals(Semester.SUMMER, got.semester());
        assertEquals(Completion.EXAM, got.completion());
        assertEquals(classHours, got.classHours());
        assertEquals(classAbsences, got.classAbsences());
    }

    @Test
    void delete() {
        dao.delete(2L);
        assertThrows(NotFoundException.class, () -> dao.findById(2L));
    }
}