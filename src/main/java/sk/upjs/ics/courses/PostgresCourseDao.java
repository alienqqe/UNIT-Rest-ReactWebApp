package sk.upjs.ics.courses;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.User;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.*;

public class PostgresCourseDao implements CourseDao {
    private final JdbcOperations jdbcOperations;

    private final String selectCoursesQuery = "SELECT id, name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences FROM courses";

    private final ResultSetExtractor<List<Course>> resultSetExtractor = CourseResultSetExtractor.coursesExtractor();

    public PostgresCourseDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Course create(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is null");
        }
        if (course.id() != null) {
            throw new IllegalArgumentException("Course id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO courses (name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences) " +
                "VALUES (?, ?, ?, ?::semester_type, ?::completion_type, ?, ?, ?, ?, ?, ?)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setString(1, course.name());
            ps.setString(2, course.code());
            ps.setInt(3, course.credits());
            ps.setString(4, course.semester().name());
            ps.setString(5, course.completion().name());
            ps.setObject(6, course.classHours().get(ClassType.LECTURE));
            ps.setObject(7, course.classHours().get(ClassType.PRACTICE));
            ps.setObject(8, course.classHours().get(ClassType.SEMINAR));
            ps.setObject(9, course.classAbsences().get(ClassType.LECTURE));
            ps.setObject(10, course.classAbsences().get(ClassType.PRACTICE));
            ps.setObject(11, course.classAbsences().get(ClassType.SEMINAR));
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve course id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<Course> findAll() {
        return jdbcOperations.query(selectCoursesQuery, resultSetExtractor);
    }

    @Override
    public Course findById(long id) {
        String query = selectCoursesQuery + " WHERE id = ?";
        List<Course> courses = jdbcOperations.query(query, resultSetExtractor, id);
        if (courses == null || courses.isEmpty()) {
            throw new NotFoundException("Course with id " + id + " not found");
        }
        return courses.getFirst();
    }

    @Override
    public List<Course> findByIds(Collection<Long> courseIds) {
        String query = selectCoursesQuery +
                " WHERE id = ANY (?)";

        return jdbcOperations.query(query, CourseResultSetExtractor.coursesExtractor(), courseIds);
    }

    @Override
    public Course update(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course is null");
        }
        if (course.id() == null) {
            throw new IllegalArgumentException("Course doesn't have id");
        }

        String query = "UPDATE courses SET name = ?, code = ?, credits = ?, semester = ?::semester_type, completion = ?::completion_type, " +
                "lecture_hours = ?, practice_hours = ?, seminar_hours = ?, lecture_absences = ?, practice_absences = ?, seminar_absences = ? WHERE id = ?";

        jdbcOperations.update(
                query,
                course.name(),
                course.code(),
                course.credits(),
                course.semester().name(),
                course.completion().name(),
                course.classHours().get(ClassType.LECTURE),
                course.classHours().get(ClassType.PRACTICE),
                course.classHours().get(ClassType.SEMINAR),
                course.classAbsences().get(ClassType.LECTURE),
                course.classAbsences().get(ClassType.PRACTICE),
                course.classAbsences().get(ClassType.SEMINAR),
                course.id()
        );

        return findById(course.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM courses WHERE id = ?";
        jdbcOperations.update(query, id);
    }

    @Override
    public int fromResources() {
        MemoryCourseDao memoryCourseDao = new MemoryCourseDao(new ArrayList<>());

        int loadedItems = memoryCourseDao.fromResources();

        String query = "INSERT INTO courses (id, name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences) " +
                "VALUES (?, ?, ?, ?, ?::semester_type, ?::completion_type, ?, ?, ?, ?, ?, ?)";
        for (Course course : memoryCourseDao.findAll()) {
            jdbcOperations.update(
                    query,
                    course.id(),
                    course.name(),
                    course.code(),
                    course.credits(),
                    course.semester().name(),
                    course.completion().name(),
                    course.classHours().get(ClassType.LECTURE),
                    course.classHours().get(ClassType.PRACTICE),
                    course.classHours().get(ClassType.SEMINAR),
                    course.classAbsences().get(ClassType.LECTURE),
                    course.classAbsences().get(ClassType.PRACTICE),
                    course.classAbsences().get(ClassType.SEMINAR)
            );
        }

        return loadedItems;
    }
}
