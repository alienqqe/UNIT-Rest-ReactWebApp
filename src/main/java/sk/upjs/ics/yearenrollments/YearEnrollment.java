package sk.upjs.ics.yearenrollments;

import lombok.With;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.users.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Year;

import static sk.upjs.ics.yearenrollments.YearEnrollmentConst.*;

@With
public record YearEnrollment(
        Long id,
        short academicYear,
        User student,
        Major major,
        short yearOfStudy
) {
    public static YearEnrollment fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static YearEnrollment fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        short academicYear = rs.getShort(aliasPrefix + "academic_year");
        short yearOfStudy = rs.getShort(aliasPrefix + "year_of_study");

        return new YearEnrollment(id, academicYear, null, null, yearOfStudy);
    }

    @Override
    public String toString() {
        return academicYear + "/" + (academicYear + 1) + " - " + yearOfStudy + major.code();
    }
}
