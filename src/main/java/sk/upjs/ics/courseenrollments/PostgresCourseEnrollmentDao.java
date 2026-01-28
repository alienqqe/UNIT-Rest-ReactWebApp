package sk.upjs.ics.courseenrollments;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.yearenrollments.YearEnrollment;
import sk.upjs.ics.yearenrollments.YearEnrollmentResultSetExtractor;

import java.util.ArrayList;
import java.util.List;

public class PostgresCourseEnrollmentDao implements CourseEnrollmentDao {
    private final JdbcOperations jdbcOperations;

    public PostgresCourseEnrollmentDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void enroll(long yearEnrollmentId, long courseId) {
        String query = "INSERT INTO course_enrollments (year_enrollment_id, course_id, grade) VALUES (?, ?, ?)";
        jdbcOperations.update(query, yearEnrollmentId, courseId, null);
    }

    @Override
    public void setGrade(Grade grade, long yearEnrollmentId, long courseId) {
        String query = "UPDATE course_enrollments SET grade = ?::grade_type WHERE year_enrollment_id = ? AND course_id = ?";
        jdbcOperations.update(query, grade.name(), yearEnrollmentId, courseId);
    }

    @Override
    public Grade getGrade(long yearEnrollmentId, long courseId) {
        String query = "SELECT grade FROM course_enrollments WHERE year_enrollment_id = ? AND course_id = ?";
        return jdbcOperations.queryForObject(query, Grade.class, yearEnrollmentId, courseId);
    }

    @Override
    public boolean isEnrolled(long yearEnrollmentId, long courseId) {
        String query = "SELECT EXISTS(SELECT * FROM course_enrollments WHERE year_enrollment_id = ? AND course_id = ?)";
        Boolean enrolled = jdbcOperations.queryForObject(query, Boolean.class, yearEnrollmentId, courseId);
        if (enrolled == null) {
            throw new IllegalStateException("Failed to check for enrollment");
        }
        return enrolled;
    }

    @Override
    public List<CourseWithGrade> findCoursesWithGradesByYearEnrollmentId(long yearEnrollmentId) {
        return findCoursesWithGradesByYearEnrollmentIdIn(new Long[]{yearEnrollmentId});
    }

    @Override
    public List<CourseWithGrade> findCoursesWithGradesByYearEnrollmentIdIn(Long[] yearEnrollmentIds) {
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
                        "       c.seminar_absences  AS seminar_absences, " +
                        "       ce.grade            AS grade " +
                        "FROM course_enrollments ce " +
                        "         LEFT JOIN courses c ON c.id = ce.course_id " +
                        "WHERE ce.year_enrollment_id = ANY (?)";

        return jdbcOperations.query(
                query,
                rs -> {
                    List<CourseWithGrade> coursesWithGrades = new ArrayList<>();
                    while (rs.next()) {
                        Course course = Course.fromResultSet(rs);
                        String gradeStr = rs.getString("grade");
                        Grade grade = (gradeStr == null) ? null : Grade.valueOf(gradeStr);
                        CourseWithGrade courseWithGrade = new CourseWithGrade(course, grade);
                        coursesWithGrades.add(courseWithGrade);
                    }
                    return coursesWithGrades;
                },
                (Object) yearEnrollmentIds
        );
    }

    @Override
    public List<YearEnrollment> findYearEnrollmentsByCourseId(long courseId) {
        String query =
                "SELECT ye.id            AS ye_id, " +
                "       ye.academic_year AS ye_academic_year, " +
                "       ye.student_id    AS ye_student_id, " +
                "       ye.major_id      AS ye_major_id, " +
                "       ye.year_of_study AS ye_year_of_study, " +
                " " +
                "       u.id             AS u_id, " +
                "       u.name           AS u_name, " +
                "       u.surname        AS u_surname, " +
                "       u.email          AS u_email, " +
                "       u.gender         AS u_gender, " +
                "       u.birthdate      AS u_birthdate, " +
                "       u.active         AS u_active, " +
                "       u.role           AS u_role, " +
                " " +
                "       m.id             AS m_id, " +
                "       m.name           AS m_name, " +
                "       m.code           AS m_code, " +
                "       m.years_of_study AS m_years_of_study " +
                " " +
                "FROM course_enrollments ce " +
                "         INNER JOIN year_enrollments ye ON ye.id = ce.year_enrollment_id " +
                "         LEFT JOIN users u ON u.id = ye.student_id " +
                "         LEFT JOIN majors m ON m.id = ye.major_id " +
                "WHERE ce.course_id = ?";

        return jdbcOperations.query(query, YearEnrollmentResultSetExtractor.yearEnrollmentsExtractor(), courseId);
    }

    @Override
    public void unenroll(long yearEnrollmentId, long courseId) {
        String query = "DELETE FROM course_enrollments WHERE year_enrollment_id = ? AND course_id = ?";
        jdbcOperations.update(query, yearEnrollmentId, courseId);
    }
}
