package sk.upjs.ics.rooms;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.exceptions.NotFoundException;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PostgresRoomDaoTest extends TestContainers {
    private PostgresRoomDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresRoomDao(jdbcOperations);
    }

    @Test
    void create() {
        assertThrows(IllegalArgumentException.class, () -> dao.create(null));

        Room room = new Room(5L, "HALL-A", "Main building, 2nd floor", 120);

        Room finalRoom = room;
        assertThrows(IllegalArgumentException.class, () -> dao.create(finalRoom));

        room = room.withId(null);

        var got = dao.create(room);

        assertNotNull(got);
        assertNotNull(got.id());
        assertNotEquals(0L, got.id());
        assertEquals("HALL-A", got.code());
        assertEquals("Main building, 2nd floor", got.location());
        assertEquals(120, got.capacity());
    }

    @Test
    void findAll() {
        List<Room> got = dao.findAll().stream()
                .sorted(Comparator.comparingLong(Room::id))
                .toList();

        assertFalse(got.isEmpty());
        assertEquals(2, got.size());

        assertEquals(1L, got.get(0).id());
        assertEquals("LAB-A1", got.get(0).code());
        assertEquals("5 Oak Avenue, Ground floor", got.get(0).location());
        assertEquals(60, got.get(0).capacity());

        assertEquals(2L, got.get(1).id());
        assertEquals("STU-102", got.get(1).code());
        assertEquals("12 Maple Street, 1st floor", got.get(1).location());
        assertEquals(60, got.get(1).capacity());
    }

    @Test
    void findById() {
        assertThrows(NotFoundException.class, () -> dao.findById(-5L));

        var got = dao.findById(1L);
        assertEquals(1L, got.id());
        assertEquals("LAB-A1", got.code());
        assertEquals("5 Oak Avenue, Ground floor", got.location());
        assertEquals(60, got.capacity());
    }

    @Test
    void update() {
        assertThrows(IllegalArgumentException.class, () -> dao.update(null));

        Room room = new Room(null, "STU-202", "12 Maple Street, 2nd floor", 80);

        Room finalRoom = room;
        assertThrows(IllegalArgumentException.class, () -> dao.update(finalRoom));

        room = room.withId(2L);

        var got = dao.update(room);
        assertEquals(2L, got.id());
        assertEquals("STU-202", got.code());
        assertEquals("12 Maple Street, 2nd floor", got.location());
        assertEquals(80, got.capacity());
    }

    @Test
    void delete() {
        var created = dao.create(new Room(null, "TMP-1", "Temp room", 30));

        dao.delete(created.id());

        assertThrows(NotFoundException.class, () -> dao.findById(created.id()));
    }
}
