package sk.upjs.ics.majorcourses;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.CourseResultSetExtractor;
import sk.upjs.ics.exceptions.NotFoundException;

import java.util.*;

public class PostgresMajorCourseDao implements MajorCourseDao {
    private final JdbcOperations jdbcOperations;

    public PostgresMajorCourseDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void create(long majorId, long courseId, Integer[] yearsOfStudy, Requirement requirement) {
        if (requirement == null) {
            throw new IllegalArgumentException("Requirement is null");
        }
        if (yearsOfStudy == null || yearsOfStudy.length == 0) {
            throw new IllegalArgumentException("yearsOfStudy empty");
        }

        String query = "INSERT INTO unit.majors_courses (major_id, course_id, year_of_study, requirement) VALUES (?, ?, ?, ?::course_requirement_type)";
        List<Object[]> batchArgs = Arrays.stream(yearsOfStudy)
                .map(year -> new Object[]{
                        majorId,
                        courseId,
                        year,
                        requirement.name()
                })
                .toList();

        jdbcOperations.batchUpdate(query, batchArgs);
    }


    @Override
    public void update(long majorId, long courseId, Integer[] yearsOfStudy, Requirement requirement) {
        if (requirement == null) {
            throw new IllegalArgumentException("Requirement is null");
        }
        if (yearsOfStudy == null || yearsOfStudy.length == 0) {
            throw new IllegalArgumentException("yearsOfStudy empty");
        }

        String query = "UPDATE majors_courses SET requirement = ?::course_requirement_type WHERE major_id = ? AND course_id = ? AND year_of_study = ?";

        List<Object[]> batchArgs = Arrays.stream(yearsOfStudy)
                .map(year -> new Object[]{
                        requirement.name(),
                        majorId,
                        courseId,
                        year
                })
                .toList();

        jdbcOperations.batchUpdate(query, batchArgs);
    }

    @Override
    public Requirement getRequirement(long majorId, long courseId) {
        String query = "SELECT * FROM majors_courses WHERE major_id = ? AND course_id = ?";
        return jdbcOperations.query(query, rs -> {
                    if (rs.next()) {
                        String req = rs.getString("requirement");
                        return Requirement.valueOf(req);
                    }
                    throw new NotFoundException(
                            "No requirement found for majorId=" + majorId + " and courseId=" + courseId
                    );
                },
                majorId,
                courseId);
    }

    @Override
    public List<Integer> findYearsByMajorIdAndCourseId(long majorId, long courseId) {
        String query = "SELECT year_of_study FROM majors_courses WHERE major_id = ? AND course_id = ? AND year_of_study IS NOT NULL";
        return jdbcOperations.query(
                query,
                rs -> {
                    List<Integer> years = new ArrayList<>();
                    while (rs.next()) {
                        years.add(rs.getInt("year_of_study"));
                    }
                    return years;
                },
                majorId,
                courseId
        );
    }

    @Override
    public List<Course> findCoursesByMajorIdAndYear(long majorId, int year) {
        String query = "SELECT c.id AS id, c.name AS name, c.code AS code, c.credits AS credits, c.semester AS semester, c.completion AS completion, c.lecture_hours AS lecture_hours, c.practice_hours AS practice_hours, c.seminar_hours AS seminar_hours, c.lecture_absences AS lecture_absences, c.practice_absences AS practice_absences, c.seminar_absences AS seminar_absences " +
                "FROM majors_courses mc " +
                "JOIN courses c ON mc.course_id = c.id " +
                "WHERE major_id = ? AND year_of_study = ?";
        return jdbcOperations.query(query, CourseResultSetExtractor.coursesExtractor(),
                majorId,
                year
        );
    }

    @Override
    public Map<Long, Requirement> findRequirementsByCourseIdInAndMajorId(Long[] courseIds, long majorId) {
        String query = "SELECT course_id, requirement FROM majors_courses " +
                "WHERE course_id = ANY (?) AND major_id = ?";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, Requirement> requirementsByCourseId = new HashMap<>();
                    while (rs.next()) {
                        long courseId = rs.getLong("course_id");
                        Requirement requirement = Requirement.valueOf(rs.getString("requirement"));
                        requirementsByCourseId.put(courseId, requirement);
                    }
                    return requirementsByCourseId;
                },
                courseIds,
                majorId
        );
    }

    @Override
    public List<Course> findCoursesByMajorId(long majorId) {
        String query = "SELECT DISTINCT " +
                "    c.id AS id, " +
                "    c.name AS name, " +
                "    c.code AS code, " +
                "    c.credits AS credits, " +
                "    c.semester AS semester, " +
                "    c.completion AS completion, " +
                "    c.lecture_hours AS lecture_hours, " +
                "    c.practice_hours AS practice_hours, " +
                "    c.seminar_hours AS seminar_hours, " +
                "    c.lecture_absences AS lecture_absences, " +
                "    c.practice_absences AS practice_absences, " +
                "    c.seminar_absences AS seminar_absences " +
                "FROM majors_courses mc " +
                "         LEFT JOIN courses c ON mc.course_id = c.id " +
                "WHERE mc.major_id = ?";

        return jdbcOperations.query(
                query,
                CourseResultSetExtractor.coursesExtractor(),
                majorId
        );
    }

    @Override
    public Map<Long, List<Integer>> findRecommendedYearsByCourseIdIn(Long[] courseIds) {
        String query = "SELECT course_id, " +
                "       year_of_study " +
                "FROM majors_courses mc " +
                "WHERE course_id = ANY (?)";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<Integer>> recommendedYearsByCourseId = new HashMap<>();
                    while (rs.next()) {
                        long courseId = rs.getLong("course_id");
                        List<Integer> years = recommendedYearsByCourseId.computeIfAbsent(courseId, k -> new ArrayList<>());

                        int year = rs.getInt("year_of_study");
                        years.add(year);
                    }
                    return recommendedYearsByCourseId;
                },
                (Object) courseIds
        );
    }

    @Override
    public void delete(long majorId, long courseId) {
        String majorCourseQuery = "DELETE FROM majors_courses WHERE major_id = ? AND course_id = ?";
        jdbcOperations.update(majorCourseQuery, majorId, courseId);
    }
}