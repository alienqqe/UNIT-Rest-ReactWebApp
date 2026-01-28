package sk.upjs.ics.majorcourses;

import sk.upjs.ics.courses.Course;

import java.util.List;
import java.util.Map;


public interface MajorCourseDao {
    void create(long majorId, long courseId, Integer[] yearsOfStudy, Requirement requirement);

    void update(long majorId, long courseId, Integer[] yearsOfStudy, Requirement requirement);

    Requirement getRequirement(long majorId, long courseId);

    List<Integer> findYearsByMajorIdAndCourseId(long majorId, long courseId);

    List<Course> findCoursesByMajorIdAndYear(long majorId, int year);

    Map<Long, Requirement> findRequirementsByCourseIdInAndMajorId(Long[] courseIds, long majorId);

    List<Course> findCoursesByMajorId(long majorId);

    Map<Long, List<Integer>> findRecommendedYearsByCourseIdIn(Long[] courseIds);

    void delete(long majorId, long courseId);
}
