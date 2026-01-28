package sk.upjs.ics.classesmemberships;

import sk.upjs.ics.classes.Class;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ClassMembershipDao {
    void enroll(long userId, long classId);

    boolean isEnrolled(long userId, long classId);

    List<Class> findClassesByUserId(long userId);

    List<User> findUsersByClassIdAndRole(long classId, Role role);

    Map<Long, List<User>> findUsersByClassIdInAndRole(Long[] classIds, Role role);

    Map<Long, Integer> countTakenSpotsByClassIdIn(Long[] classIds);

    Map<Long, Boolean> findEnrollmentByClassIdInAndUserId(Long[] classIds, long userId);

    void unenroll(long userId, long classId);

    void unenrollByUserIdCourseIdAndInterval(long userId, long courseId, LocalDate from, LocalDate to);
}
