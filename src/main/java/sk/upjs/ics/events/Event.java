package sk.upjs.ics.events;

import lombok.With;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@With
public record Event(
        Long id,
        Course course,
        Class cls,
        Room room,
        LocalDate date,
        LocalTime startsAt,
        LocalTime endsAt,
        EventCategory category,
        EventType type,
        boolean canceled,
        String description,
        Integer capacity
) {
    public static Event fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static Event fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        LocalDate date = rs.getDate(aliasPrefix + "date").toLocalDate();
        LocalTime startsAt = rs.getTime(aliasPrefix + "start_at").toLocalTime();
        LocalTime endsAt = rs.getTime(aliasPrefix + "ends_at").toLocalTime();
        EventType type = EventType.valueOf(rs.getString(aliasPrefix + "type"));
        boolean canceled = rs.getBoolean(aliasPrefix + "canceled");
        String description = rs.getString(aliasPrefix + "description");
        String tempCapacity = rs.getString(aliasPrefix + "capacity");
        Integer capacity = null;
        if (tempCapacity != null) {
            capacity = Integer.parseInt(tempCapacity);
        }

        return new Event(id, null, null, null, date, startsAt, endsAt, null, type, canceled, description, capacity);
    }

    public double getDuration() {
        return Duration.between(startsAt, endsAt).toMinutes();
    }
}
