package sk.upjs.ics.majors;

import sk.upjs.ics.courses.Course;
import sk.upjs.ics.majorcourses.Requirement;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface MajorService {
    List<Major> listAllMajors();

    List<Major> listAllMajorsOrderByName();

    List<Course> listCoursesForMajor(long majorId);

    Map<Long, Requirement> getRequirementsByCourseInAndMajor(Collection<Long> courseIds, long majorId);

    Map<Long, List<Integer>> listRecommendedYearsByCourseIn(List<Long> courseIds);

    Major createMajor(Major major);

    Major updateMajor(Major major);

    void deleteMajor(long majorId);
}
