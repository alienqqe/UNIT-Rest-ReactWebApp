package sk.upjs.ics.users;

import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

@With
public record User(
        Long id,
        String name,
        String surname,
        String email,
        Gender gender,
        LocalDate birthdate,
        boolean active,
        Role role
) {
    public User withId(Long newId) {
        return new User(newId, name, surname, email, gender, birthdate, active, role);
    }

    public static User fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static User fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        String name = rs.getString(aliasPrefix + "name");
        String surname = rs.getString(aliasPrefix + "surname");
        String email = rs.getString(aliasPrefix + "email");
        Gender gender = Gender.valueOf(rs.getString(aliasPrefix + "gender"));
        LocalDate birthdate = rs.getDate(aliasPrefix + "birthdate").toLocalDate();
        boolean active = rs.getBoolean(aliasPrefix + "active");
        Role role = Role.valueOf(rs.getString(aliasPrefix + "role"));

        return new User(id, name, surname, email, gender, birthdate, active, role);
    }
}
