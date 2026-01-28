package sk.upjs.ics.ui.courses;

import sk.upjs.ics.courses.Course;
import sk.upjs.ics.majorcourses.Requirement;
import sk.upjs.ics.users.User;

import java.util.List;

public record AvailableCourseItemData(
        Course course,
        List<User> instructors,
        List<Integer> recommendedYears,
        Requirement requirement
) {
}
