package sk.upjs.ics.security;

public interface AuthDao {
    PrincipalWithPassword getPrincipalWithPasswordByPassword(String email);

    void updatePassword(long userId, String passwordHash);
}
