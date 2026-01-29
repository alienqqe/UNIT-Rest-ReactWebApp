package sk.upjs.ics.security;

import org.springframework.security.crypto.bcrypt.BCrypt;
import sk.upjs.ics.Factory;
import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.UserDao;

public class AuthServiceImpl implements AuthService {
    AuthDao authDao = Factory.INSTANCE.getAuthDao();
    UserDao userDao = Factory.INSTANCE.getUserDao();

    @Override
    public Principal authenticateUser(String email, String password) throws AuthenticationException {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email is null or empty");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is null or empty");
        }

        PrincipalWithPassword principal = null;
        try {
            principal = authDao.getPrincipalWithPasswordByPassword(email);
        } catch (NotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }

        if (principal == null) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        boolean ok = BCrypt.checkpw(password, principal.getPassword());
        if (!ok) {
            throw new AuthenticationException("Invalid credentials");
        }

        return principal.getPrincipal();
    }

    @Override
    public void updatePasswordForUser(long userId, String newPassword) {
        if (newPassword == null || newPassword.isEmpty()) {
            throw new IllegalArgumentException("New password is null or empty");
        }

        if (userDao.findById(userId) == null) {
            throw new NotFoundException("User not found");
        }

        String passwordHash = BCrypt.hashpw(newPassword, BCrypt.gensalt());
        authDao.updatePassword(userId, passwordHash);
    }

    @Override
    public String generatePasswordForUser(long userId) {
        if (userDao.findById(userId) == null) {
            throw new IllegalArgumentException("User not found");
        }

        String password = SecurityUtil.generatePassword(12);
        String passwordHash = BCrypt.hashpw(password, BCrypt.gensalt());
        authDao.updatePassword(userId, passwordHash);
        return password;
    }
}
