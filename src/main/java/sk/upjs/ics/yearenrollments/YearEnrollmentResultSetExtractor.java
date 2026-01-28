package sk.upjs.ics.yearenrollments;

import org.springframework.jdbc.core.ResultSetExtractor;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.users.User;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class YearEnrollmentResultSetExtractor {
    public static ResultSetExtractor<List<YearEnrollment>> yearEnrollmentsExtractor() {
        return rs -> {
            List<YearEnrollment> yearEnrollments = new ArrayList<>();
            Map<Long, User> processedStudents = new HashMap<>();
            Map<Long, Major> processedMajors = new HashMap<>();

            while (rs.next()) {
                YearEnrollment yearEnrollment = YearEnrollment.fromResultSet(rs, "ye_");
                if (yearEnrollment == null) {
                    throw new IllegalStateException("Failed to retrieve year enrollment from database");
                }

                long studentId = rs.getLong("u_id");
                User student = processedStudents.get(studentId);
                if (student == null) {
                    student = User.fromResultSet(rs, "u_");
                    processedStudents.put(studentId, student);
                }
                yearEnrollment = yearEnrollment.withStudent(student);

                long majorId = rs.getLong("m_id");
                Major major = processedMajors.get(majorId);
                if (major == null) {
                    major = Major.fromResultSet(rs, "m_");
                    processedMajors.put(majorId, major);
                }
                yearEnrollment = yearEnrollment.withMajor(major);

                yearEnrollments.add(yearEnrollment);
            }
            return yearEnrollments;
        };
    }
}
