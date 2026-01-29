package sk.upjs.ics.users;

import jakarta.mail.MessagingException;
import sk.upjs.ics.Factory;
import sk.upjs.ics.mail.MailService;
import sk.upjs.ics.mail.MailUtil;
import sk.upjs.ics.security.AuthService;

import java.time.LocalDate;
import java.util.*;

public class UserServiceImpl implements UserService {
    UserDao userDao = Factory.INSTANCE.getUserDao();
    AuthService authService = Factory.INSTANCE.getAuthService();
    MailService mailService = Factory.INSTANCE.getMailService();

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
            throw new IllegalArgumentException("User email is longer than 100 characters");
        }
        if (!MailUtil.isValid(user.email())) {
            throw new IllegalArgumentException("User email is not valid");
        }

        if (user.gender() == null) {
            throw new IllegalArgumentException("User gender is null");
        }

        if (user.birthdate() == null) {
            throw new IllegalArgumentException("User birthdate is null");
        }
        if (user.birthdate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("User birthdate is greater than now");
        }

        if (user.role() == null) {
            throw new IllegalArgumentException("User role is null");
        }
        if (user.role().equals(Role.ADMIN)) {
            throw new IllegalArgumentException("Can't create admin user");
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

    @Override
    public List<User> listAllUsers() {
        return userDao.findAll();
    }

    @Override
    public List<User> listAllUsersOrderByFirstNameAsc() {
        return listAllUsers().stream()
                .sorted(Comparator.comparing(User::name))
                .toList();
    }

    @Override
    public User createUser(User user) {
        if (user.id() != null) {
            throw new IllegalArgumentException("User id must be null");
        }
        validate(user);
        if (userDao.findByEmail(user.email()) != null) {
            throw new IllegalArgumentException("User with this email already exists");
        }

        user = userDao.create(user);
        String password = authService.generatePasswordForUser(user.id());
        try {
            mailService.sendNewUserEmail(user.email(), password);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

        return user;
    }

    @Override
    public User updateUser(User user) {
        if (user.id() == null) {
            throw new IllegalArgumentException("User id is null");
        }
        validate(user);
        return userDao.update(user);
    }

    @Override
    public void deleteUser(long userId) {
        userDao.delete(userId);
    }

}
