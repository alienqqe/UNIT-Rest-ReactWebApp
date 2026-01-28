package sk.upjs.ics.classes;

import org.springframework.jdbc.core.ResultSetExtractor;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ClassResultSetExtractor {
    public static ResultSetExtractor<List<Class>> classesExtractor() {
        return rs -> {
            List<Class> classes = new ArrayList<>();
            Map<Long, Course> processedCourses = new HashMap<>();
            Map<Long, Room> processedRooms = new HashMap<>();

            while (rs.next()) {
                Class cls = Class.fromResultSet(rs, "cl_");
                if (cls == null) {
                    throw new IllegalStateException("Failed to retrieve class from database");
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

                cls = new Class(cls.id(), course, room, cls.type(), cls.dayOfWeek(), cls.startsAt(), cls.endsAt(), cls.validFrom(), cls.validTo(), cls.description(), cls.capacity());

                classes.add(cls);
            }
            return classes;
        };
    }
}
