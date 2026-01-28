package sk.upjs.ics.security;

import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.exceptions.AuthorizationException;
import sk.upjs.ics.users.Role;

public class AuthService {


    private final AuthDao authDao;


    public AuthService(AuthDao authDao) {
        this.authDao = authDao;
    }


    public void login(String email, String password) throws AuthenticationException {
        Principal principal = authDao.authenticate(email, password);
        Auth.INSTANCE.login(principal);
    }


    public void logout() {
        Auth.INSTANCE.logout();
    }


    public void requireRole(Role role) {
        if (!Auth.INSTANCE.isAuthenticated()) {
            throw new AuthorizationException("User not logged in");
        }


        if (Auth.INSTANCE.getPrincipal().getRole() != role) {
            throw new AuthorizationException("Access denied");
        }
    }
}