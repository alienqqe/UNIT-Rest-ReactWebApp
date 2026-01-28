package sk.upjs.ics.yearenrollments;

import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.calendar.CalendarUtil;
import sk.upjs.ics.calendar.Interval;
import sk.upjs.ics.classesmemberships.ClassMembershipDao;
import sk.upjs.ics.courseenrollments.CourseEnrollmentDao;
import sk.upjs.ics.courseenrollments.CourseWithGrade;
import sk.upjs.ics.eventregistration.EventRegistrationDao;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserDao;

import java.util.*;

public class YearEnrollmentServiceImpl implements YearEnrollmentService {
    UserDao userDao = Factory.INSTANCE.getUserDao();
    YearEnrollmentDao yearEnrollmentDao = Factory.INSTANCE.getYearEnrollmentDao();
    CourseEnrollmentDao courseEnrollmentDao = Factory.INSTANCE.getCourseEnrollmentDao();
    ClassMembershipDao classMembershipDao = Factory.INSTANCE.getClassMembershipDao();
    EventRegistrationDao eventRegistrationDao = Factory.INSTANCE.getEventRegistrationDao();

    CalendarService calendarService = Factory.INSTANCE.getCalendarService();

    @Override
    public void enrollCourseToYearEnrollment(long courseId, long yearEnrollmentId) {
        courseEnrollmentDao.enroll(yearEnrollmentId, courseId);
    }

    @Override
    public List<YearEnrollment> listYearEnrollmentsForStudent(long studentId) {
        User user = userDao.findById(studentId);
        if (!user.role().equals(Role.STUDENT)) {
            throw new IllegalArgumentException("Id don't belong to a student");
        }
        List<YearEnrollment> yearEnrollments = yearEnrollmentDao.findByStudentId(studentId);
        yearEnrollments.sort(Comparator.comparing(YearEnrollment::academicYear).reversed());
        return yearEnrollments;
    }

    @Override
    public List<CourseWithGrade> listCoursesWithGradesForYearEnrollmentIn(Collection<Long> yearEnrollmentIds) {
        if (yearEnrollmentIds == null) {
            throw new IllegalArgumentException("Year enrollment ids is null");
        }
        if (yearEnrollmentIds.isEmpty()) {
            return new ArrayList<>();
        }

        return courseEnrollmentDao.findCoursesWithGradesByYearEnrollmentIdIn(yearEnrollmentIds.toArray(Long[]::new));
    }

    @Override
    public List<CourseWithGrade> listCoursesWithGradesForYearEnrollment(long yearEnrollmentId) {
        return courseEnrollmentDao.findCoursesWithGradesByYearEnrollmentId(yearEnrollmentId);
    }

    @Override
    public YearEnrollment getCurrentYearEnrollmentForStudent(long studentId) {
        User user = userDao.findById(studentId);
        if (!user.role().equals(Role.STUDENT)) {
            throw new IllegalArgumentException("Id don't belong to a student");
        }

        return yearEnrollmentDao.findByStudentIdAndAcademicYear(studentId, calendarService.getCurrentAcademicYear());
    }

    @Override
    public void unenrollCourseFromYearEnrollment(long courseId, long yearEnrollmentId) {
        YearEnrollment yearEnrollment = yearEnrollmentDao.findById(yearEnrollmentId);
        long studentId = yearEnrollment.student().id();
        short academicYear = yearEnrollment.academicYear();
        Interval interval = CalendarUtil.getAcademicYearInterval(academicYear);
        classMembershipDao.unenrollByUserIdCourseIdAndInterval(studentId, courseId, interval.from(), interval.to());
        eventRegistrationDao.unenrollByUserIdCourseIdAndInterval(studentId, courseId, interval.from(), interval.to());
        courseEnrollmentDao.unenroll(yearEnrollmentId, courseId);
    }
}
