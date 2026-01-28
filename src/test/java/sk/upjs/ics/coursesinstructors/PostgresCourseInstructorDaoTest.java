package sk.upjs.ics.coursesinstructors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresCourseInstructorDaoTest extends TestContainers {
    private PostgresCourseInstructorDao dao;
    private JdbcOperations jdbcOperations;

    @BeforeEach
    void setUp() {
        jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresCourseInstructorDao(jdbcOperations);
    }

    @Test
    void isEnrolled() {
        assertTrue(dao.isEnrolled(1L, 2L));
        assertFalse(dao.isEnrolled(2L, 1L));
    }

    @Test
    void enrollAndFindCoursesByInstructorId() {
        assertFalse(dao.isEnrolled(2L, 2L));

        dao.enroll(2L, 2L);

        assertTrue(dao.isEnrolled(2L, 2L));
        List<Course> courses = dao.findCoursesByInstructorId(2L).stream()
                .sorted(Comparator.comparingLong(Course::id))
                .toList();
        assertEquals(2, courses.size());

        assertEquals(1L, courses.getFirst().id());
        assertEquals("Algorithms and Data Structures", courses.getFirst().name());
        assertEquals("ADS", courses.getFirst().code());
        assertEquals(7, courses.getFirst().credits());
        assertEquals(Semester.SUMMER, courses.getFirst().semester());
        assertEquals(Completion.ASSESSMENT, courses.getFirst().completion());

        assertEquals(2L, courses.get(1).id());
        assertEquals("Math 101", courses.get(1).name());
        assertEquals("MATH101", courses.get(1).code());
        assertEquals(5, courses.get(1).credits());
        assertEquals(Semester.WINTER, courses.get(1).semester());
        assertEquals(Completion.EXAM, courses.get(1).completion());
    }

    @Test
    void findCoursesByInstructorId() {
        dao.enroll(2L, 2L);

        var got = dao.findCoursesByInstructorId(2L).stream()
                .sorted(Comparator.comparingLong(Course::id))
                .toList();

        assertEquals(2, got.size());
        assertEquals(1L, got.getFirst().id());
        assertEquals(2L, got.get(1).id());
        assertTrue(dao.findCoursesByInstructorId(3L).isEmpty());
    }

    @Test
    void findInstructorsByCourseId() {
        insertInstructor(4L, "peter.novak@instructor.test");
        dao.enroll(1L, 4L);

        var got = dao.findInstructorsByCourseId(1L).stream()
                .sorted(Comparator.comparingLong(User::id))
                .toList();

        assertEquals(2, got.size());
        assertEquals(2L, got.getFirst().id());
        assertEquals("Zuzana", got.getFirst().name());
        assertEquals(Role.INSTRUCTOR, got.getFirst().role());

        assertEquals(4L, got.get(1).id());
        assertEquals("Instructor4", got.get(1).name());
        assertEquals(Role.INSTRUCTOR, got.get(1).role());

        assertTrue(dao.findInstructorsByCourseId(2L).isEmpty());
    }

    @Test
    void unenroll() {
        assertTrue(dao.isEnrolled(1L, 2L));

        dao.unenroll(1L, 2L);

        assertFalse(dao.isEnrolled(1L, 2L));
        assertTrue(dao.findInstructorsByCourseId(1L).isEmpty());
    }

    private void insertInstructor(long id, String email) {
        jdbcOperations.update(
                "INSERT INTO users (id, name, surname, email, password_hash, gender, birthdate, active, role) " +
                        "VALUES (?, ?, ?, ?, ?, ?::gender_type, ?, ?, ?::role_type)",
                id,
                "Instructor" + id,
                "Test",
                email,
                "hash" + id,
                Gender.MALE.name(),
                LocalDate.parse("1980-01-01"),
                true,
                Role.INSTRUCTOR.name()
        );
    }

    private void insertCourse(long id, String name, String code, int credits, Semester semester, Completion completion) {
        jdbcOperations.update(
                "INSERT INTO courses (id, name, code, credits, semester, completion) " +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                id,
                name,
                code,
                credits,
                semester.name(),
                completion.name()
        );
    }
}
