package sk.upjs.ics.courses;

import org.springframework.jdbc.core.ResultSetExtractor;

import java.util.ArrayList;
import java.util.List;

public final class CourseResultSetExtractor {
    public static ResultSetExtractor<List<Course>> coursesExtractor() {
        return rs -> {
            List<Course> courses = new ArrayList<>();
            while (rs.next()) {
                Course course = Course.fromResultSet(rs);
                courses.add(course);
            }
            return courses;
        };
    }
}
