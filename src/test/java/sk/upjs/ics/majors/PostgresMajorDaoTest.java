package sk.upjs.ics.majors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.exceptions.NotFoundException;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresMajorDaoTest extends TestContainers {
    private PostgresMajorDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresMajorDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        Major major = new Major(5L, "Applied Informatics", "AI", (short) 3);

        Major finalMajor = major;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalMajor));

        major = major.withId(null);

        var got = dao.create(major);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals("Applied Informatics", got.name());
        assertEquals("AI", got.code());
        assertEquals((short) 3, got.yearsOfStudy());
    }

    @Test
    void findAll() {
        List<Major> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(Major::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(1, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals("INFORMATICS", got.get(0).name());
        assertEquals("Ib", got.get(0).code());
        assertEquals((short) 3, got.get(0).yearsOfStudy());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(1L);
        assertEquals(1L, got.id());
        assertEquals("INFORMATICS", got.name());
        assertEquals("Ib", got.code());
        assertEquals((short) 3, got.yearsOfStudy());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        Major major = new Major(null, "Applied Informatics", "AIb", (short) 4);

        Major finalMajor = major;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalMajor));

        major = major.withId(1L);

        var got = dao.update(major);
        assertEquals(1L, got.id());
        assertEquals("Applied Informatics", got.name());
        assertEquals("AIb", got.code());
        assertEquals((short) 4, got.yearsOfStudy());
    }

    @Test
    void delete() {
        var created = dao.create(new Major(null, "Physics", "PHY", (short) 3));

        dao.delete(created.id());

        assertThrows(NotFoundException.class, () -> dao.findById(created.id()));
    }
}
