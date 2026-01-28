package sk.upjs.ics.ui.admin.users;

import sk.upjs.ics.courses.Course;
import sk.upjs.ics.users.User;
import sk.upjs.ics.yearenrollments.YearEnrollment;

import java.time.Year;

public interface AdminUserNavActions {
    void showEditUser(User user);

    void showCourses(User user);

    void showYearRegistration(User user);
}
