package sk.upjs.ics.ui.admin.courses;

import sk.upjs.ics.courses.Course;

public interface AdminCourseCrudActions {
    void createCourse(Course course);

    void updateCourse(Course course);

    void deleteCourse(Course course);
}
