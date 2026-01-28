package sk.upjs.ics.coursesinstructors;

import sk.upjs.ics.courses.Course;
import sk.upjs.ics.users.User;

import java.util.List;

public interface CourseInstructorDao {
    void enroll(long courseId, long instructorId);

    boolean isEnrolled(long courseId, long instructorId);

    List<User> findInstructorsByCourseId(long courseId);

    List<Course> findCoursesByInstructorId(long instructorId);

    void unenroll(long courseId, long instructorId);
}
