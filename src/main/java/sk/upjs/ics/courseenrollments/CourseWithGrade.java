package sk.upjs.ics.courseenrollments;

import lombok.With;
import sk.upjs.ics.courses.Course;

@With
public record CourseWithGrade(
        Course course,
        Grade grade
) {
}
