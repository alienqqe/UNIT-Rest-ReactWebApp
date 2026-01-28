package sk.upjs.ics.classes;

import lombok.With;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@With
public record Class(
    Long id,
    Course course,
    Room room,
    ClassType type,
    DayOfWeek dayOfWeek,
    LocalTime startsAt,
    LocalTime endsAt,
    LocalDate validFrom,
    LocalDate validTo,
    String description,
    Integer capacity
) {
    public static Class fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static Class fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        ClassType type = ClassType.valueOf(rs.getString(aliasPrefix + "type"));
        DayOfWeek dayOfWeek = DayOfWeek.valueOf(rs.getString(aliasPrefix + "day_of_week"));
        LocalTime startsAt = rs.getTime(aliasPrefix + "starts_at").toLocalTime();
        LocalTime endsAt = rs.getTime(aliasPrefix + "ends_at").toLocalTime();
        LocalDate validFrom = rs.getDate(aliasPrefix + "valid_from").toLocalDate();
        LocalDate validTo = rs.getDate(aliasPrefix + "valid_to").toLocalDate();
        String description = rs.getString(aliasPrefix + "description");
        String tempCapacity = rs.getString(aliasPrefix + "capacity");
        Integer capacity = null;
        if (tempCapacity != null) {
            capacity = Integer.parseInt(tempCapacity);
        }

        return new Class(id, null, null, type, dayOfWeek, startsAt, endsAt, validFrom, validTo, description, capacity);
    }
}
