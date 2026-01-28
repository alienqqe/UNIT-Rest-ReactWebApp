package sk.upjs.ics.rooms;

import sk.upjs.ics.majors.Major;

import java.util.List;

public interface RoomService {
    List<Room> listAllRooms();

    List<Room> listAllRoomsOrderByCode();

    Room createRoom(Room room);

    Room updateRoom(Room room);

    void deleteRoom(long roomId);
}
