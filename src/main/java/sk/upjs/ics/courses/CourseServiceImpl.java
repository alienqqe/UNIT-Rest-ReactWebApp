package sk.upjs.ics.courses;

import sk.upjs.ics.Factory;

import java.util.Comparator;
import java.util.List;

public class CourseServiceImpl implements CourseService {
    private final CourseDao courseDao = Factory.INSTANCE.getCourseDao();

    @Override
    public Course createCourse(Course course) {
        if (course.id() != null) {
            throw new IllegalArgumentException("Course id must be null");
        }
        validate(course);
        return courseDao.create(course);
    }

    @Override
    public List<Course> listAllCourses() {
        return courseDao.findAll();
    }

    @Override
    public List<Course> listAllCoursesOrderByName() {
        return listAllCourses().stream()
                .sorted(Comparator.comparing(Course::name))
                .toList();
    }

    @Override
    public Course updateCourse(Course course) {
        if (course.id() == null) {
            throw new IllegalArgumentException("Course id is null");
        }
        validate(course);
        return courseDao.update(course);
    }

    @Override
    public void deleteCourse(long courseId) {
        courseDao.delete(courseId);
    }

    private void validate(Course course) {
        if (course.name() == null || course.name().isEmpty()) {
            throw new IllegalArgumentException("Course name is null or empty");
        }
        if (course.name().length() > 100) {
            throw new IllegalArgumentException("Course name is longer than 100 characters");
        }

        if (course.code() == null || course.code().isEmpty()) {
            throw new IllegalArgumentException("Course code is null or empty");
        }
        if (course.code().length() > 32) {
            throw new IllegalArgumentException("Course code is longer than 32 characters");
        }

        if (course.credits() <= 0) {
            throw new IllegalArgumentException("Course credits is less or equal to 0");
        }

        if (course.semester() == null) {
            throw new IllegalArgumentException("Course semester is null");
        }

        if (course.completion() == null) {
            throw new IllegalArgumentException("Course completion is null");
        }

        course.classHours().forEach((type, hours) -> {
            if (hours != null && hours <= 0) {
                throw new IllegalArgumentException("Course hours is less or equal to 0");
            }
        });

        course.classAbsences().forEach((type, absences) -> {
            if (absences != null && absences < 0) {
                throw new IllegalArgumentException("Course absences is less than 0");
            }
        });
    }
}
