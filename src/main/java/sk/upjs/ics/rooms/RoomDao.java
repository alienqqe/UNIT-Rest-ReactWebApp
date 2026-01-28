package sk.upjs.ics.rooms;

import java.util.List;

public interface RoomDao {
    Room create(Room room);

    List<Room> findAll();

    Room findById(long id);

    Room update(Room room);

    void delete(long id);
}
