package sk.upjs.ics.ui.admin.courses;

import sk.upjs.ics.courses.Course;

public interface AdminCourseNavActions {
    void showClasses(Course course);

    void showInstructors(Course course);

    void showSpecialEvents(Course course);

    void showEditCourse(Course course);
}
