package sk.upjs.ics.yearenrollments;

import sk.upjs.ics.courseenrollments.CourseWithGrade;

import java.util.Collection;
import java.util.List;

public interface YearEnrollmentService {
    void enrollCourseToYearEnrollment(long courseId, long yearEnrollmentId);

    List<YearEnrollment> listYearEnrollmentsForStudent(long studentId);

    List<CourseWithGrade> listCoursesWithGradesForYearEnrollmentIn(Collection<Long> yearEnrollmentIds);

    List<CourseWithGrade> listCoursesWithGradesForYearEnrollment(long yearEnrollmentId);

    YearEnrollment getCurrentYearEnrollmentForStudent(long studentId);

    void unenrollCourseFromYearEnrollment(long courseId, long yearEnrollmentId);
}
