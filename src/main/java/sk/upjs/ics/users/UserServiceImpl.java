package sk.upjs.ics.users;

import sk.upjs.ics.Factory;
import sk.upjs.ics.rooms.Room;

import java.time.LocalDate;
import java.util.*;

public class UserServiceImpl implements UserService {
    UserDao userDao = Factory.INSTANCE.getUserDao();

    private void validate(User user) {
        if (user.name() == null || user.name().isEmpty()) {
            throw new IllegalArgumentException("User name is null or empty");
        }
        if (user.name().length() > 100) {
            throw new IllegalArgumentException("User name is longer than 100 characters");
        }

        if (user.surname() == null || user.surname().isEmpty()) {
            throw new IllegalArgumentException("User surname is null or empty");
        }

        if (user.surname().length() > 100) {
            throw new IllegalArgumentException("User surname is longer than 32 characters");
        }

        if (user.email() == null || user.email().isEmpty()) {
            throw new IllegalArgumentException("User email is null or empty");
        }
        if (user.email().length() > 100) {
            throw new IllegalArgumentException("User email is longer than 32 characters");
        }
        if (user.gender() == null) {
            throw new IllegalArgumentException("User gender is null");
        }
        if (user.birthdate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("User birthdate is greater than now");
        }
//        if (user.active() == null) {
//            throw new IllegalArgumentException("User active is null");
//        }
        if (user.role() == null) {
            throw new IllegalArgumentException("User role is null");
        }
    }

    @Override
    public Map<Long, List<User>> listInstructorsByCourseIn(Collection<Long> courseIds) {
        if (courseIds == null) {
            throw new IllegalArgumentException("Course ids is null");
        }
        if (courseIds.isEmpty()) {
            return new HashMap<>();
        }

        return userDao.findInstructorsByCourseIdIn(courseIds.toArray(Long[]::new));
    }

    @Override
    public Map<Long, List<User>> listInstructorsByClassIn(Collection<Long> classIds) {
        if (classIds == null) {
            throw new IllegalArgumentException("Class ids is null");
        }
        if (classIds.isEmpty()) {
            return new HashMap<>();
        }

        return userDao.findInstructorsByClassIdIn(classIds.toArray(Long[]::new));
    }

    @Override
    public Map<Long, List<User>> listInstructorsByEventIn(Collection<Long> eventIds) {
        if (eventIds == null) {
            throw new IllegalArgumentException("Event ids is null");
        }
        if (eventIds.isEmpty()) {
            return new HashMap<>();
        }

        return userDao.findUsersByEventIdInAndRole(eventIds.toArray(Long[]::new), Role.INSTRUCTOR);
    }
}
