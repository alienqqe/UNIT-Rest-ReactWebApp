package sk.upjs.ics.majorcourse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.majorcourses.PostgresMajorCourseDao;
import sk.upjs.ics.majorcourses.Requirement;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PostgresMajorCourseDaoTest extends TestContainers {
    private PostgresMajorCourseDao dao;

    @BeforeEach
    void setUp() {
        JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresMajorCourseDao(jdbcOperations);
    }

    @Test
    void create() {
            Integer[] years = {1, 2, 3};
            dao.create(2L, 1L, years, Requirement.COMPULSORY);
            Requirement resultReq = dao.getRequirement(1L, 1L);
            assertEquals(Requirement.COMPULSORY, resultReq);

            List<Integer> ys = dao.findYearsByMajorIdAndCourseId(2L, 1L);
            assertEquals(3, ys.size());
            assertTrue(ys.contains(1));
            assertTrue(ys.contains(2));
            assertTrue(ys.contains(3));
    }

    @Test
    void update() {
        Integer[] years = {2, 3};
        Requirement initialReq = Requirement.COMPULSORY;
        Requirement newReq = Requirement.COMPULSORY_ELECTIVE;
        dao.create(2L, 1L, years, initialReq);
        dao.update(2L, 1L, years, newReq);
        Requirement updated = dao.getRequirement(2L, 1L);
        assertEquals(newReq, updated);

        List<Integer> ys = dao.findYearsByMajorIdAndCourseId(2L, 1L);
        assertEquals(2, ys.size());
        assertTrue(ys.contains(2));
        assertTrue(ys.contains(3));
    }

    @Test
    void getRequirement() {
        dao.create(2L, 3L, new Integer[]{3}, Requirement.COMPULSORY);
        var result = dao.getRequirement(2L, 3L);
        assertEquals(Requirement.COMPULSORY, result);
    }

    @Test
    void findYearsByMajorIdAndCourseId() {
        List<Integer> years = dao.findYearsByMajorIdAndCourseId(1L, 2L);
        assertTrue(years.contains(2));
        assertTrue(years.contains(3));
        assertEquals(2, years.size());
    }

    @Test
    void findCoursesByMajorAndYear() {
        List<Course> courses = dao.findCoursesByMajorIdAndYear(1L, 2);
        assertEquals(2, courses.size());
        List<Long> courseIds = courses.stream().map(Course::id).toList();
        assertTrue(courseIds.contains(1L));
        assertTrue(courseIds.contains(2L));
    }

    @Test
    void delete() {
        dao.delete(3L, 2L);
        assertThrows(NotFoundException.class,
                () -> dao.getRequirement(3L, 60L));

    }
}
