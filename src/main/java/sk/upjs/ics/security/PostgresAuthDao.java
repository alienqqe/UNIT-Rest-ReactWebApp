package sk.upjs.ics.security;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.Role;

import java.util.List;


public class PostgresAuthDao implements AuthDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAuthDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    private final String selectPrincipalWithPasswordQuery = "SELECT id, name, email, role, password_hash FROM users WHERE email = ?";

    private final RowMapper<PrincipalWithPassword> rowMapper = (rs, rowNum) -> {
        var principal = new Principal();
        principal.setId(rs.getLong("id"));
        principal.setName(rs.getString("name"));
        principal.setEmail(rs.getString("email"));
        principal.setRole(Role.valueOf(rs.getString("role")));

        var principalWithPassword = new PrincipalWithPassword();
        principalWithPassword.setPrincipal(principal);
        principalWithPassword.setPassword(rs.getString("password_hash"));
        return principalWithPassword;
    };

    @Override
    public PrincipalWithPassword getPrincipalWithPasswordByPassword(String email) {
        if (email == null || email.isEmpty()) {
            throw new IllegalArgumentException("Email is null or empty");
        }

        List<PrincipalWithPassword> principal = jdbcOperations.query(selectPrincipalWithPasswordQuery, rowMapper, email);
        if (principal.isEmpty()) {
            throw new NotFoundException("User with email " + email + " not found");
        }
        return principal.getFirst();
    }

    @Override
    public void updatePassword(long userId, String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("Password hash is null or empty");
        }

        String query = "UPDATE users SET password_hash = ? WHERE id = ?";
        jdbcOperations.update(query, passwordHash, userId);
    }
}