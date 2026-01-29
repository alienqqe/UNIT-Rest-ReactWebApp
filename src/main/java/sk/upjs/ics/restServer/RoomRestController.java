package sk.upjs.ics.restServer;

import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import sk.upjs.ics.Factory;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.rooms.RoomDao;

@RestController
@RequestMapping("/rooms")
public class RoomRestController {

    private final RoomDao roomDao = Factory.INSTANCE.getRoomDao();

    @GetMapping
    public List<Room> getAllRooms(@RequestParam(value = "q", required = false) String query) {
        List<Room> rooms = roomDao.findAll();
        return filterRooms(rooms, query);
    }

    @GetMapping("/{id}")
    public Room getRoom(@PathVariable("id") long id) {
        Room room = roomDao.findById(id);
        if (room == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found: " + id);
        }
        return room;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Room create(@RequestBody Room room) {
        try {
            return roomDao.create(room.withId(null));
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room code already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @PutMapping("/{id}")
    public Room update(@PathVariable("id") long id, @RequestBody Room room) {
        Room existing = roomDao.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found: " + id);
        }
        try {
            return roomDao.update(room.withId(id));
        } catch (DuplicateKeyException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Room code already exists", e);
        } catch (DataAccessException | IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") long id) {
        
        Room existing = roomDao.findById(id);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found: " + id);
        }

        roomDao.delete(id);
    }

    private List<Room> filterRooms(List<Room> rooms, String query) {
        if (query == null || query.isBlank()) {
            return rooms;
        }
        String q = query.toLowerCase();
        return rooms.stream()
                .filter(r -> contains(r.code(), q) || contains(r.location(), q)
                        || (r.capacity() != null && String.valueOf(r.capacity()).contains(q)))
                .toList();
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase().contains(query);
    }
}
