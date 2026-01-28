package sk.upjs.ics.ui.admin.rooms;

import sk.upjs.ics.rooms.Room;

public interface AdminRoomCrudActions {
    void create(Room room);

    void update(Room room);

    void delete(Room room);
}
