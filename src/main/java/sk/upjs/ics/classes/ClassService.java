package sk.upjs.ics.classes;

import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.util.*;

public interface ClassService {
    Class createClass(Class cls);

    void enrollUserToClass(long userId, long classId);

    List<Class> listAllClasses();

    List<Class> listClassesForCourseOrderByDate(long courseId);

    List<Class> listAllClassesOrderByDate();

    Map<Long, List<User>> getUsersByClassForRole(Collection<Long> classIds, Role role);

    Map<Long, List<Class>> listActiveClassesByCourseIdIn(Collection<Long> courseIds);

    Map<Long, Integer> getTakenSpotsByClassIn(Collection<Long> classIds);

    Map<Long, Boolean> isEnrolledByClassInForUser(Collection<Long> classIds, long userId);

    Class updateClass(Class cls);

    void deleteClass(long classId);

    void unenrollUserFromClass(long userId, long classId);
}
