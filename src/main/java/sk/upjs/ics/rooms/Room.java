package sk.upjs.ics.rooms;

import lombok.With;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@With
public record Room(
        Long id,
        String code,
        String location,
        Integer capacity
) {
     public Room withId(Long newId) {
        return new Room(newId, code, location, capacity);
    }

    public static Room fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static Room fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        String code = rs.getString(aliasPrefix + "code");
        String location = rs.getString(aliasPrefix + "location");
        String tempCapacity = rs.getString(aliasPrefix + "capacity");
        Integer capacity = null;
        if (tempCapacity != null) {
            capacity = Integer.parseInt(tempCapacity);
        }

        return new Room(id, code, location, capacity);
    }
}
