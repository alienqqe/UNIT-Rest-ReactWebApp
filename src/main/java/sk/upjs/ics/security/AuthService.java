package sk.upjs.ics.security;

import sk.upjs.ics.exceptions.AuthenticationException;

public interface AuthService {
    Principal authenticateUser(String email, String password) throws AuthenticationException;

    void updatePasswordForUser(long userId, String newPassword);

    String generatePasswordForUser(long userId);
}