package sk.upjs.ics.coursesinstructors;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.CourseResultSetExtractor;
import sk.upjs.ics.users.*;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Scanner;

public class PostgresCourseInstructorDao implements CourseInstructorDao {
    private final JdbcOperations jdbcOperations;

    public PostgresCourseInstructorDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void enroll(long courseId, long instructorId) {
        String query = "INSERT INTO courses_instructors (course_id, instructor_id) VALUES (?, ?)";
        jdbcOperations.update(query, courseId, instructorId);
    }

    @Override
    public boolean isEnrolled(long courseId, long instructorId) {
        String query = "SELECT EXISTS(SELECT * FROM courses_instructors WHERE course_id = ? AND instructor_id = ?)";
        Boolean enrolled = jdbcOperations.queryForObject(query, Boolean.class, courseId, instructorId);
        if (enrolled == null) {
            throw new IllegalStateException("Failed to check for enrollment");
        }
        return enrolled;
    }

    @Override
    public List<User> findInstructorsByCourseId(long courseId) {
        String query =
                "SELECT " +
                "    u.id AS id, " +
                "    u.name AS name, " +
                "    u.surname AS surname, " +
                "    u.email AS email, " +
                "    u.gender AS gender, " +
                "    u.birthdate AS birthdate, " +
                "    u.active AS active, " +
                "    u.role AS role " +
                "FROM courses_instructors ci " +
                "         INNER JOIN users u ON u.id = ci.instructor_id " +
                "WHERE ci.course_id = ?";

        return jdbcOperations.query(query, UserResultSetExtractor.usersExtractor(), courseId);
    }

    @Override
    public List<Course> findCoursesByInstructorId(long instructorId) {
        String query =
                "SELECT c.id                AS id, " +
                "       c.name              AS name, " +
                "       c.code              AS code, " +
                "       c.credits           AS credits, " +
                "       c.semester          AS semester, " +
                "       c.completion        AS completion, " +
                "       c.lecture_hours     AS lecture_hours, " +
                "       c.practice_hours    AS practice_hours, " +
                "       c.seminar_hours     AS seminar_hours, " +
                "       c.lecture_absences  AS lecture_absences, " +
                "       c.practice_absences AS practice_absences, " +
                "       c.seminar_absences  AS seminar_absences " +
                "FROM courses_instructors ci " +
                "         INNER JOIN courses c ON c.id = ci.course_id " +
                "WHERE ci.instructor_id = ?";

        return jdbcOperations.query(query, CourseResultSetExtractor.coursesExtractor(), instructorId);
    }

//    public List<Long> findCourseIdsByInstructorId(long instructorId) {
//        String query = "SELECT course_id FROM courses_instructors WHERE instructor_id = ?";
//        return jdbcOperations.query(
//                query,
//                rs -> {
//                    List<Long> ids = new ArrayList<>();
//                    while (rs.next()) {
//                        ids.add(rs.getLong("course_id"));
//                    }
//                    return ids;
//                },
//                instructorId
//        );
//    }
//
//    public List<Long> findInstructorIdsByCourseId(long courseId) {
//        String query = "SELECT instructor_id FROM courses_instructors WHERE course_id = ?";
//        return jdbcOperations.query(
//                query,
//                rs -> {
//                    List<Long> ids = new ArrayList<>();
//                    while (rs.next()) {
//                        ids.add(rs.getLong("instructor_id"));
//                    }
//                    return ids;
//                },
//                courseId
//        );
//    }

    @Override
    public void unenroll(long courseId, long instructorId) {
        String query = "DELETE FROM courses_instructors WHERE course_id = ? AND instructor_id = ?";
        jdbcOperations.update(query, courseId, instructorId);
    }

    public int fromResources() {
        Scanner sc;
        try {
            InputStream coursesInstructorsInputStream = MemoryUserDao.class.getResourceAsStream("../sample_data/courses-instructors.csv");
            if (coursesInstructorsInputStream == null) {
                throw new FileNotFoundException("Could not find the resource file");
            }
            sc = new Scanner(coursesInstructorsInputStream);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        String query = "INSERT INTO courses_instructors (course_id, instructor_id) VALUES (?, ?)";

        int loaded = 0;
        sc.nextLine(); // skip header
        while (sc.hasNextLine()) {
            String line = sc.nextLine();
            if (line.isBlank()) {
                continue;
            }

            String[] parts = line.splitWithDelimiters(",", 0);

            long courseId = Long.parseLong(parts[0]);
            long instructorId = Long.parseLong(parts[2]);
            if (isEnrolled(courseId, instructorId)) {
                continue;
            }

            jdbcOperations.update(query, courseId, instructorId);
            loaded++;
        }
        return loaded;
    }
}
