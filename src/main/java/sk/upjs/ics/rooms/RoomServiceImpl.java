package sk.upjs.ics.rooms;

import sk.upjs.ics.Factory;
import sk.upjs.ics.majors.Major;

import java.util.Comparator;
import java.util.List;

public class RoomServiceImpl implements RoomService {
    private final RoomDao roomDao = Factory.INSTANCE.getRoomDao();

    private void validate(Room room) {
        if (room.code() == null || room.code().isEmpty()) {
            throw new IllegalArgumentException("Room code is null or empty");
        }
        if (room.code().length() > 32) {
            throw new IllegalArgumentException("Room code is longer than 100 characters");
        }

        if (room.location() == null || room.location().isEmpty()) {
            throw new IllegalArgumentException("Room location is null or empty");
        }
        if (room.location().length() > 100) {
            throw new IllegalArgumentException("Room location is longer than 32 characters");
        }

        if (room.capacity() < 0) {
            throw new IllegalArgumentException("Room capacity is less than 0");
        }
    }

    @Override
    public List<Room> listAllRooms() {
        return roomDao.findAll();
    }

    @Override
    public List<Room> listAllRoomsOrderByCode() {
        return listAllRooms().stream()
                .sorted(Comparator.comparing(Room::code))
                .toList();
    }

    @Override
    public Room createRoom(Room room) {
        if (room.id() != null) {
            throw new IllegalArgumentException("Room id must be null");
        }
        validate(room);
        return roomDao.create(room);
    }

    @Override
    public Room updateRoom(Room room) {
        if (room.id() == null) {
            throw new IllegalArgumentException("Room id is null");
        }
        validate(room);
        return roomDao.update(room);
    }

    @Override
    public void deleteRoom(long roomId) {
        roomDao.delete(roomId);
    }
}
