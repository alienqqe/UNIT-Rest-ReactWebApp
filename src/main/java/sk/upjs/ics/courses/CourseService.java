package sk.upjs.ics.courses;

import java.util.List;

public interface CourseService {
    Course createCourse(Course course);

    List<Course> listAllCourses();

    List<Course> listAllCoursesOrderByName();

    Course updateCourse(Course course);

    void deleteCourse(long courseId);
}
