package sk.upjs.ics.users;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.crypto.bcrypt.BCrypt;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.exceptions.NotFoundException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresUserDaoTest extends TestContainers {
    private PostgresUserDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresUserDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        User user = new User(4L, "Jan", "Hrasko", "jan.hrasko@student.upjs.sk", Gender.MALE, LocalDate.parse("2004-01-07"), true, Role.STUDENT);

        User finalUser = user;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalUser));

        user = user.withId(null);

        var got = dao.create(user);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals("Jan", got.name());
        assertEquals("Hrasko", got.surname());
        assertEquals("jan.hrasko@student.upjs.sk", got.email());
        assertEquals(Gender.MALE, got.gender());
        assertEquals(LocalDate.parse("2004-01-07"), got.birthdate());
        assertTrue(got.active());
        assertEquals(Role.STUDENT, got.role());
    }

    @Test
    void findAll() {
        List<User> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(User::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(3, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals("John", got.get(0).name());
        assertEquals("Doe", got.get(0).surname());
        assertEquals("john.doe@student.upjs.sk", got.get(0).email());
        assertEquals(Gender.MALE, got.get(0).gender());
        assertEquals(LocalDate.parse("2004-03-12"), got.get(0).birthdate());
        assertTrue(got.get(0).active());
        assertEquals(Role.STUDENT, got.get(0).role());

        assertEquals(2L, got.get(1).id());
        assertEquals("Zuzana", got.get(1).name());
        assertEquals("Novakova", got.get(1).surname());
        assertEquals("zuzana.novakova@instructor.upjs.sk", got.get(1).email());
        assertEquals(Gender.FEMALE, got.get(1).gender());
        assertEquals(LocalDate.parse("2000-02-22"), got.get(1).birthdate());
        assertTrue(got.get(1).active());
        assertEquals(Role.INSTRUCTOR, got.get(1).role());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(2L);
        assertEquals(2L, got.id());
        assertEquals("Zuzana", got.name());
        assertEquals("Novakova", got.surname());
        assertEquals("zuzana.novakova@instructor.upjs.sk", got.email());
        assertEquals(Gender.FEMALE, got.gender());
        assertEquals(LocalDate.parse("2000-02-22"), got.birthdate());
        assertTrue(got.active());
        assertEquals(Role.INSTRUCTOR, got.role());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        User user = new User(null, "Johnny", "Doe2", "johnny.doe2@student.upjs.sk", Gender.MALE, LocalDate.parse("2003-03-12"), false, Role.STUDENT);

        User finalUser = user;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalUser));

        user = user.withId(1L);

        var got = dao.update(user);
        assertEquals(1L, got.id());
        assertEquals("Johnny", got.name());
        assertEquals("Doe2", got.surname());
        assertEquals("johnny.doe2@student.upjs.sk", got.email());
        assertEquals(Gender.MALE, got.gender());
        assertEquals(LocalDate.parse("2003-03-12"), got.birthdate());
        assertFalse(got.active());
        assertEquals(Role.STUDENT, got.role());
    }

    @Test
    void delete() {
        dao.delete(3L);
        assertThrows(NotFoundException.class, () -> dao.findById(3L));
    }
}
