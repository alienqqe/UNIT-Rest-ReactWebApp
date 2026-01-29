package sk.upjs.ics.users;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface UserService {
    Map<Long, List<User>> listInstructorsByCourseIn(Collection<Long> courseIds);

    Map<Long, List<User>> listInstructorsByClassIn(Collection<Long> classIds);

    Map<Long, List<User>> listInstructorsByEventIn(Collection<Long> eventIds);

    List<User> listAllUsers();

    List<User> listAllUsersOrderByFirstNameAsc();

    User createUser(User user);

    User updateUser(User user);

    void deleteUser(long userId);
}
