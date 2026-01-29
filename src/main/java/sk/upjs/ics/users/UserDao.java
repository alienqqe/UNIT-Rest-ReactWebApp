package sk.upjs.ics.users;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface UserDao {
    User create(User user);

    List<User> findAll();

    User findById(long id);

    User findByEmail(String email);

    Map<Long, List<User>> findInstructorsByClassIdIn(Long[] classIds);

    Map<Long, List<User>> findInstructorsByCourseIdIn(Long[] courseIds);

    Map<Long, List<User>> findUsersByEventIdInAndRole(Long[] eventIds, Role role);

    User update(User user);

    void delete(long id);
}
