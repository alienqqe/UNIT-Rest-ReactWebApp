package sk.upjs.ics.majors;

import lombok.With;

import java.sql.ResultSet;
import java.sql.SQLException;

@With
public record Major(
        Long id,
        String name,
        String code,
        short yearsOfStudy
) {
     public Major withId(Long newId) {
        return new Major(newId, name, code, yearsOfStudy);
    }
    
    public static Major fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static Major fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        String name = rs.getString(aliasPrefix + "name");
        String code = rs.getString(aliasPrefix + "code");
        short yearsOfStudy = rs.getShort(aliasPrefix + "years_of_study");

        return new Major(id, name, code, yearsOfStudy);
    }
}
