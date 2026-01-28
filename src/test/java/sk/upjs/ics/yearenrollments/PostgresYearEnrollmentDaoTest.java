package sk.upjs.ics.yearenrollments;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresYearEnrollmentDaoTest extends TestContainers {
    private PostgresYearEnrollmentDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresYearEnrollmentDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        YearEnrollment enrollment = new YearEnrollment(
                5L,
                (short) 2026,
                new User(3L, "Filip", "Michalik", "filip.michalik@student.upjs.sk", Gender.MALE, LocalDate.parse("2006-02-01"), true, Role.STUDENT),
                new Major(1L, "INFORMATICS", "Ib", (short) 3),
                (short) 1
        );

        YearEnrollment finalEnrollment = enrollment;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalEnrollment));

        enrollment = enrollment.withId(null);

        var got = dao.create(enrollment);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals((short) 2026, got.academicYear());
        assertEquals((short) 1, got.yearOfStudy());
        assertNotNull(got.student());
        assertEquals(3L, got.student().id());
        assertNotNull(got.major());
        assertEquals(1L, got.major().id());
    }

    @Test
    void findAll() {
        List<YearEnrollment> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(YearEnrollment::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(1, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals((short) 2025, got.get(0).academicYear());
        assertEquals((short) 2, got.get(0).yearOfStudy());
        assertEquals(1L, got.get(0).student().id());
        assertEquals(1L, got.get(0).major().id());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(1L);
        assertEquals(1L, got.id());
        assertEquals((short) 2025, got.academicYear());
        assertEquals((short) 2, got.yearOfStudy());
        assertEquals(1L, got.student().id());
        assertEquals(1L, got.major().id());
    }

    @Test
    void findByStudentId() {
        var got = dao.findByStudentId(1L);

        assertFalse(got.isEmpty());
        assertEquals(1, got.size());
        assertEquals(1L, got.getFirst().student().id());

        assertTrue(dao.findByStudentId(99L).isEmpty());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        YearEnrollment enrollment = new YearEnrollment(
                null,
                (short) 2024,
                new User(1L, "John", "Doe", "john.doe@student.upjs.sk", Gender.MALE, LocalDate.parse("2004-03-12"), true, Role.STUDENT),
                new Major(1L, "INFORMATICS", "Ib", (short) 3),
                (short) 3
        );

        YearEnrollment finalEnrollment = enrollment;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalEnrollment));

        enrollment = enrollment.withId(1L);

        var got = dao.update(enrollment);
        assertEquals(1L, got.id());
        assertEquals((short) 2024, got.academicYear());
        assertEquals((short) 3, got.yearOfStudy());
        assertEquals(1L, got.student().id());
        assertEquals(1L, got.major().id());
    }

    @Test
    void delete() {
        var created = dao.create(new YearEnrollment(
                null,
                (short) 2026,
                new User(3L, "Filip", "Michalik", "filip.michalik@student.upjs.sk", Gender.MALE, LocalDate.parse("2006-02-01"), true, Role.STUDENT),
                new Major(1L, "INFORMATICS", "Ib", (short) 3),
                (short) 1
        ));

        dao.delete(created.id());

        assertThrows(NotFoundException.class, () -> dao.findById(created.id()));
    }
}
