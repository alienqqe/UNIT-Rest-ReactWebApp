package sk.upjs.ics.security;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.crypto.bcrypt.BCrypt;
import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.users.Role;

import java.util.List;


public class PostgresAuthDao implements AuthDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAuthDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    private final String selectUserQuery = "SELECT id, name, email, role, password_hash FROM unit.users WHERE email = ?";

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
    public Principal authenticate(String email, String password) throws AuthenticationException {
        List<PrincipalWithPassword> principals = jdbcOperations.query(selectUserQuery, rowMapper, email);
        if (principals.size() > 1) {
            throw new IllegalStateException("Multiple users with the same email found.");
        }

        if (principals.isEmpty()) {
            throw new AuthenticationException("Invalid credentials.");
        }

        var principal = principals.get(0);

        boolean ok = BCrypt.checkpw(password, principal.getPassword());
        if (!ok) {
            throw new AuthenticationException("Invalid credentials.");
        }

        return principal.getPrincipal();


    }
}