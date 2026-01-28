package sk.upjs.ics.courseenrollments;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.Factory;
import sk.upjs.ics.TestContainers;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;
import sk.upjs.ics.yearenrollments.YearEnrollment;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PostgresCourseEnrollmentDaoTest extends TestContainers {
    private PostgresCourseEnrollmentDao dao;
    private JdbcOperations jdbcOperations;

    @BeforeEach
    void setUp() {
        jdbcOperations = Factory.INSTANCE.getJdbcOperations();
        dao = new PostgresCourseEnrollmentDao(jdbcOperations);
    }

    @Test
    void isEnrolled() {
        assertTrue(dao.isEnrolled(1L, 1L));
        assertFalse(dao.isEnrolled(1L, 2L));
    }

    @Test
    void enrollAndFindCoursesByYearEnrollmentId() {
        insertYearEnrollment(2L, 3L, 1L, (short) 2025, (short) 1);

        dao.enroll(2L, 2L);

        assertTrue(dao.isEnrolled(2L, 2L));
        var courses = dao.findCoursesWithGradesByYearEnrollmentId(2L).stream()
                .map(CourseWithGrade::course)
                .sorted(Comparator.comparingLong(Course::id))
                .toList();

        assertEquals(1, courses.size());
        assertEquals(2L, courses.getFirst().id());
        assertEquals("Math 101", courses.getFirst().name());
        assertEquals(Completion.EXAM, courses.getFirst().completion());
    }

    @Test
    void setGradeAndGetGrade() {
        dao.setGrade(Grade.B, 1L, 1L);
        assertEquals(Grade.B, dao.getGrade(1L, 1L));
    }

    @Test
    void findYearEnrollmentsByCourseId() {
        insertYearEnrollment(2L, 3L, 1L, (short) 2025, (short) 1);
        dao.enroll(2L, 2L);

        var enrollments = dao.findYearEnrollmentsByCourseId(2L).stream()
                .sorted(Comparator.comparingLong(YearEnrollment::id))
                .toList();

        assertEquals(2, enrollments.size());
        assertEquals(1L, enrollments.getFirst().id());
        assertEquals(2L, enrollments.get(1).id());
        assertEquals(1L, enrollments.get(1).student().id());
        assertEquals(1L, enrollments.get(1).major().id());
    }

    @Test
    void unenroll() {
        dao.unenroll(1L, 1L);
        assertFalse(dao.isEnrolled(1L, 1L));
    }

    private void insertYearEnrollment(long id, long studentId, long majorId, short academicYear, short yearOfStudy) {
        jdbcOperations.update(
                "INSERT INTO year_enrollments (id, academic_year, student_id, major_id, year_of_study) VALUES (?, ?, ?, ?, ?)",
                id,
                academicYear,
                studentId,
                majorId,
                yearOfStudy
        );
    }
}
