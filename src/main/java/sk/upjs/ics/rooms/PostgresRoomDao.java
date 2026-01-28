package sk.upjs.ics.rooms;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.exceptions.NotFoundException;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

public class PostgresRoomDao implements RoomDao {
    private final JdbcOperations jdbcOperations;

    private final String selectRoomsQuery = "SELECT id, code, location, capacity FROM rooms";

    private final ResultSetExtractor<List<Room>> resultSetExtractor = rs -> {
        List<Room> rooms = new ArrayList<>();
        while (rs.next()) {
            Room room = Room.fromResultSet(rs);
            rooms.add(room);
        }
        return rooms;
    };

    public PostgresRoomDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Room create(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room is null");
        }
        if (room.id() != null) {
            throw new IllegalArgumentException("Room id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO rooms (code, location, capacity) " +
                "VALUES (?, ?, ?)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setString(1, room.code());
            ps.setString(2, room.location());
            ps.setInt(3, room.capacity());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve room id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<Room> findAll() {
        return jdbcOperations.query(selectRoomsQuery, resultSetExtractor);
    }

    @Override
    public Room findById(long id) {
        String query = selectRoomsQuery + " WHERE id = ?";
        List<Room> rooms = jdbcOperations.query(query, resultSetExtractor, id);
        if (rooms == null || rooms.isEmpty()) {
            throw new NotFoundException("Room with id " + id + " not found");
        }
        return rooms.getFirst();
    }

    @Override
    public Room update(Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Room is null");
        }
        if (room.id() == null) {
            throw new IllegalArgumentException("Room doesn't have id");
        }

        String query = "UPDATE rooms SET code = ?, location = ?, capacity = ? WHERE id = ?";

        jdbcOperations.update(
                query,
                room.code(),
                room.location(),
                room.capacity(),
                room.id()
        );

        return findById(room.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM rooms WHERE id = ?";
        jdbcOperations.update(query, id);
    }
}
