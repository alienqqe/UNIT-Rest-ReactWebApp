package sk.upjs.ics.ui.courses;

import sk.upjs.ics.courseenrollments.CourseWithGrade;
import sk.upjs.ics.majorcourses.Requirement;

import java.util.List;

public record MyCourseItemData(
        CourseWithGrade courseWithGrade,
        List<ClassRegistrationItemData> classItemsData,
        Requirement requirement,
        boolean canUnenroll
) {
}
