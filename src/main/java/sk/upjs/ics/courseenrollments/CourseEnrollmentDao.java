package sk.upjs.ics.courseenrollments;

import sk.upjs.ics.yearenrollments.YearEnrollment;

import java.util.List;

public interface CourseEnrollmentDao {
    void enroll(long yearEnrollmentId, long courseId);

    void setGrade(Grade grade, long yearEnrollmentId, long courseId);

    Grade getGrade(long yearEnrollmentId, long courseId);

    boolean isEnrolled(long yearEnrollmentId, long courseId);

    List<CourseWithGrade> findCoursesWithGradesByYearEnrollmentId(long yearEnrollmentId);

    List<CourseWithGrade> findCoursesWithGradesByYearEnrollmentIdIn(Long[] yearEnrollmentIds);

    List<YearEnrollment> findYearEnrollmentsByCourseId(long courseId);

    void unenroll(long yearEnrollmentId, long courseId);
}
