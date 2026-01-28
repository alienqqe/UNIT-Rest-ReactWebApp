package sk.upjs.ics.classesmemberships;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.sql.Date;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresClassMembershipDaoTest extends TestContainers {
    private PostgresClassMembershipDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresClassMembershipDao(jdbcOperations);
    }

    @Test
    void isEnrolled() {
        assertTrue(dao.isEnrolled(1L, 1L));
        assertFalse(dao.isEnrolled(2L, 1L));
    }

    @Test
    void enrollAndFindClassesByUserId() {
        dao.enroll(3L, 3L);
        assertTrue(dao.isEnrolled(3L, 3L));

        var classes = dao.findClassesByUserId(1L).stream()
                .sorted(Comparator.comparingLong(Class::id))
                .toList();
        assertEquals(2, classes.size());

        Class first = classes.getFirst();
        assertEquals(1L, first.id());
        assertEquals(ClassType.LECTURE, first.type());
        assertEquals(DayOfWeek.THURSDAY, first.dayOfWeek());
        assertEquals(LocalTime.parse("15:20"), first.startsAt());
        assertEquals(LocalTime.parse("16:50"), first.endsAt());
        assertEquals(LocalDate.parse("2025-09-15"), first.validFrom());
        assertEquals(LocalDate.parse("2025-12-19"), first.validTo());
        assertNotNull(first.course());
        assertEquals(1L, first.course().id());
        assertNotNull(first.room());
        assertEquals(1L, first.room().id());
    }

    @Test
    void findUsersByClassIdAndRole() {
        assertThrows(IllegalArgumentException.class, () -> dao.findUsersByClassIdAndRole(1L, null));

        insertStudent(4L, "student4@test.upjs.sk");
        dao.enroll(4L, 1L);

        var got = dao.findUsersByClassIdAndRole(1L, Role.STUDENT).stream()
                .sorted(Comparator.comparingLong(User::id))
                .toList();

        assertEquals(2, got.size());
        assertEquals(List.of(1L, 4L), got.stream().map(User::id).toList());
        assertEquals(Role.STUDENT, got.getFirst().role());
    }

    @Test
    void unenroll() {
        assertTrue(dao.isEnrolled(1L, 2L));

        dao.unenroll(1L, 2L);

        assertFalse(dao.isEnrolled(1L, 2L));
        assertEquals(1, dao.findClassesByUserId(1L).size());
    }

    private void insertStudent(long id, String email) {
        JdbcOperations jdbc = Factory.INSTANCE.getJdbcOperations();
        jdbc.update(
                "INSERT INTO users (id, name, surname, email, password_hash, gender, birthdate, active, role) " +
                        "VALUES (?, ?, ?, ?, ?, ?::gender_type, ?, ?, ?::role_type)",
                id,
                "Student" + id,
                "Test",
                email,
                "hash" + id,
                "MALE",
                Date.valueOf("2000-01-01"),
                true,
                "STUDENT"
        );
    }
}
