package sk.upjs.ics.majors;

import sk.upjs.ics.Factory;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.majorcourses.MajorCourseDao;
import sk.upjs.ics.majorcourses.Requirement;

import java.util.*;

public class MajorServiceImpl implements MajorService {
    private final MajorDao majorDao = Factory.INSTANCE.getMajorDao();
    private final MajorCourseDao majorCourseDao = Factory.INSTANCE.getMajorCourseDao();

    private void validate(Major major) {
        if (major.name() == null || major.name().isEmpty()) {
            throw new IllegalArgumentException("Major name is null or empty");
        }
        if (major.name().length() > 100) {
            throw new IllegalArgumentException("Major name is longer than 100 characters");
        }

        if (major.code() == null || major.code().isEmpty()) {
            throw new IllegalArgumentException("Major code is null or empty");
        }
        if (major.code().length() > 32) {
            throw new IllegalArgumentException("Major code is longer than 32 characters");
        }

        if (major.yearsOfStudy() <= 0) {
            throw new IllegalArgumentException("Major credits is less or equal to 0");
        }
    }

    @Override
    public List<Major> listAllMajors() {
        return majorDao.findAll();
    }

    public List<Major> listAllMajorsOrderByName() {
        return listAllMajors().stream()
                .sorted(Comparator.comparing(Major::name))
                .toList();
    }

    @Override
    public List<Course> listCoursesForMajor(long majorId) {
        return majorCourseDao.findCoursesByMajorId(majorId);
    }

    @Override
    public Map<Long, List<Integer>> listRecommendedYearsByCourseIn(List<Long> courseIds) {
        if (courseIds == null) {
            throw new IllegalArgumentException("Course ids is null");
        }
        if (courseIds.isEmpty()) {
            return new HashMap<>();
        }

        return majorCourseDao.findRecommendedYearsByCourseIdIn(courseIds.toArray(Long[]::new));
    }

    @Override
    public Map<Long, Requirement> getRequirementsByCourseInAndMajor(Collection<Long> courseIds, long majorId) {
        if (courseIds == null) {
            throw new IllegalArgumentException("Course ids is null");
        }
        if (courseIds.isEmpty()) {
            return new HashMap<>();
        }

        return majorCourseDao.findRequirementsByCourseIdInAndMajorId(courseIds.toArray(Long[]::new), majorId);
    }

    @Override
    public Major createMajor(Major major) {
        if (major.id() != null) {
            throw new IllegalArgumentException("Major id must be null");
        }
        validate(major);
        return majorDao.create(major);
    }

    @Override
    public Major updateMajor(Major major) {
        if (major.id() == null) {
            throw new IllegalArgumentException("Major id is null");
        }
        validate(major);
        return majorDao.update(major);
    }

    @Override
    public void deleteMajor(long majorId) {
        majorDao.delete(majorId);
    }
}
