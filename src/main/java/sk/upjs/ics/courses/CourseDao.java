package sk.upjs.ics.courses;

import sk.upjs.ics.users.User;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CourseDao {
    Course create(Course course);

    List<Course> findAll();

    Course findById(long id);

    List<Course> findByIds(Collection<Long> courseIds);

    Course update(Course course);

    void delete(long id);

    int fromResources();
}
