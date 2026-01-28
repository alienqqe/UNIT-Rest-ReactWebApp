package sk.upjs.ics.events;

import org.springframework.jdbc.core.ResultSetExtractor;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class EventResultSetExtractor {
    public static ResultSetExtractor<List<Event>> eventsExtractor() {
        return rs -> {
            List<Event> events = new ArrayList<>();
            Map<Long, Course> processedCourses = new HashMap<>();
            Map<Long, Room> processedRooms = new HashMap<>();
            Map<Long, Class> processedClasses = new HashMap<>();

            while (rs.next()) {
                Event event = Event.fromResultSet(rs, "e_");
                if (event == null) {
                    throw new IllegalStateException("Failed to retrieve event from database");
                }

                long courseId = rs.getLong("c_id");
                Course course = processedCourses.get(courseId);
                if (course == null) {
                    course = Course.fromResultSet(rs, "c_");
                    processedCourses.put(courseId, course);
                }

                String roomIdStr = rs.getString("r_id");
                Room room = null;
                if (roomIdStr != null) {
                    long roomId = Long.parseLong(roomIdStr);
                    room = processedRooms.get(roomId);
                    if (room == null) {
                        room = Room.fromResultSet(rs, "r_");
                        processedRooms.put(roomId, room);
                    }
                }

                String classIdStr = rs.getString("cl_id");
                Class cls = null;
                EventCategory category = EventCategory.SPECIAL;
                if (classIdStr != null) {
                    long classId = Long.parseLong(classIdStr);
                    cls = processedClasses.get(classId);
                    if (cls == null) {
                        cls = Class.fromResultSet(rs, "cl_");
                        if (cls != null) {
                            cls = cls
                                    .withCourse(course)
                                    .withRoom(room);
                        }
                        processedClasses.put(classId, cls);
                    }
                    category = EventCategory.CLASS;
                }

                event = new Event(event.id(), course, cls, room, event.date(), event.startsAt(), event.endsAt(), category, event.type(), event.canceled(), event.description(), event.capacity());

                events.add(event);
            }
            return events;
        };
    }
}
