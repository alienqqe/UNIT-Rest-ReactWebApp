package sk.upjs.ics.users;

import org.springframework.jdbc.core.ResultSetExtractor;

import java.util.ArrayList;
import java.util.List;

public final class UserResultSetExtractor {
    public static ResultSetExtractor<List<User>> usersExtractor() {
        return rs -> {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                User user = User.fromResultSet(rs);
                users.add(user);
            }
            return users;
        };
    }
}
