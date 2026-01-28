package sk.upjs.ics.ui;

import sk.upjs.ics.courses.Course;
import sk.upjs.ics.users.User;

public interface MainNavActions {
    void showTimetable();

    void showAdminClasses(Course course);

    void showAdminInstructors(Course course);

    void showAdminSpecialEvents(Course course);

    void showEditUser(User user);

    void showCourses(User user);

    void showYearRegistration(User user);

    void showHome();
}
