package sk.upjs.ics.users;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.exceptions.NotFoundException;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.util.*;
import java.util.stream.Collectors;

public class PostgresUserDao implements UserDao {
    private final JdbcOperations jdbcOperations;

    private final String selectUsersQuery = "SELECT id, name, surname, email, gender, birthdate, active, role FROM users";

    private final ResultSetExtractor<List<User>> resultSetExtractor = UserResultSetExtractor.usersExtractor();

    public PostgresUserDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public User create(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is null");
        }
        if (user.id() != null) {
            throw new IllegalArgumentException("User id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO users (name, surname, email, gender, birthdate, active, role) " +
                "VALUES (?, ?, ?, ?::gender_type, ?, ?, ?::role_type)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setString(1, user.name());
            ps.setString(2, user.surname());
            ps.setString(3, user.email());
            ps.setString(4, null);
            ps.setString(5, user.gender().name());
            ps.setDate(6, Date.valueOf(user.birthdate()));
            ps.setBoolean(7, user.active());
            ps.setString(8, user.role().name());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve user id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<User> findAll() {
        return jdbcOperations.query(selectUsersQuery, resultSetExtractor);
    }

    @Override
    public User findById(long id) {
        String query = selectUsersQuery + " WHERE id = ?";
        List<User> users = jdbcOperations.query(query, resultSetExtractor, id);
        if (users == null || users.isEmpty()) {
            throw new NotFoundException("User with id " + id + " not found");
        }
        return users.getFirst();
    }

    @Override
    public Map<Long, List<User>> findInstructorsByClassIdIn(Long[] classIds) {
        String query = "SELECT u.id AS u_id, " +
                "       u.name AS u_name, " +
                "       u.surname AS u_surname, " +
                "       u.email AS u_email, " +
                "       u.gender AS u_gender, " +
                "       u.birthdate AS u_birthdate, " +
                "       u.active AS u_active, " +
                "       u.role AS u_role, " +
                "       cm.class_id AS cm_class_id " +
                "FROM users u " +
                "         LEFT JOIN classes_memberships cm ON u.id = cm.user_id " +
                "WHERE u.role = 'INSTRUCTOR' AND cm.class_id = ANY (?)";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<User>> instructorsByClassId = new HashMap<>();
                    Map<Long, User> processedInstructors = new HashMap<>();
                    while (rs.next()) {
                        long classId = rs.getLong("cm_class_id");
                        if (!instructorsByClassId.containsKey(classId)) {
                            instructorsByClassId.put(classId, new ArrayList<>());
                        }
                        List<User> instructors = instructorsByClassId.get(classId);

                        long instructorId = rs.getLong("u_id");
                        if (instructorId == 0) continue;
                        User instructor = processedInstructors.get(instructorId);
                        if (instructor == null) {
                            instructor = User.fromResultSet(rs, "u_");
                            processedInstructors.put(instructorId, instructor);
                        }
                        instructors.add(instructor);
                    }

                    return instructorsByClassId;
                },
                (Object) classIds
        );
    }

    @Override
    public Map<Long, List<User>> findInstructorsByCourseIdIn(Long[] courseIds) {
        String query = "SELECT u.id AS u_id, " +
                "       u.name AS u_name, " +
                "       u.surname AS u_surname, " +
                "       u.email AS u_email, " +
                "       u.gender AS u_gender, " +
                "       u.birthdate AS u_birthdate, " +
                "       u.active AS u_active, " +
                "       u.role AS u_role, " +
                "       ci.course_id AS ci_course_id " +
                "FROM users u " +
                "         LEFT JOIN courses_instructors ci ON u.id = ci.instructor_id " +
                "WHERE ci.course_id = ANY (?)";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<User>> instructorsByCourseId = new HashMap<>();
                    Map<Long, User> processedInstructors = new HashMap<>();
                    while (rs.next()) {
                        long courseId = rs.getLong("ci_course_id");
                        if (!instructorsByCourseId.containsKey(courseId)) {
                            instructorsByCourseId.put(courseId, new ArrayList<>());
                        }
                        List<User> instructors = instructorsByCourseId.get(courseId);

                        long instructorId = rs.getLong("u_id");
                        if (instructorId == 0) continue;
                        User instructor = processedInstructors.get(instructorId);
                        if (instructor == null) {
                            instructor = User.fromResultSet(rs, "u_");
                            processedInstructors.put(instructorId, instructor);
                        }
                        instructors.add(instructor);
                    }
                    return instructorsByCourseId;
                },
                (Object) courseIds
        );
    }

    @Override
    public Map<Long, List<User>> findUsersByEventIdInAndRole(Long[] eventIds, Role role) {
        String query = "SELECT u.id AS id, name, surname, email, gender, birthdate, active, role, er.special_event_id AS event_id FROM users u " +
                "LEFT JOIN event_registrations er ON u.id = er.user_id " +
                "WHERE er.special_event_id = ANY (?) " +
                "AND u.role = ?::role_type";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<User>> usersByEventId = new HashMap<>();
                    Map<Long, User> computedUsers = new HashMap<>();
                    while (rs.next()) {
                        long eventId = rs.getLong("event_id");
                        List<User> users = usersByEventId.computeIfAbsent(eventId, k -> new ArrayList<>());

                        long userId = rs.getLong("id");
                        User user = computedUsers.get(userId);
                        if (user == null) {
                            user = User.fromResultSet(rs);
                            computedUsers.put(userId, user);
                        }
                        users.add(user);
                    }
                    return usersByEventId;
                },
                eventIds,
                role.name()
        );
    }

    @Override
    public User update(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is null");
        }
        if (user.id() == null) {
            throw new IllegalArgumentException("User doesn't have id");
        }

        String query = "UPDATE users SET name = ?, surname = ?, email = ?, gender = ?::gender_type, " +
                "birthdate = ?, active = ?, role = ?::role_type WHERE id = ?";

        jdbcOperations.update(
                query,
                user.name(),
                user.surname(),
                user.email(),
                user.gender().name(),
                Date.valueOf(user.birthdate()),
                user.active(),
                user.role().name(),
                user.id()
        );

        return findById(user.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM users WHERE id = ?";
        jdbcOperations.update(query, id);
    }

    @Override
    public int fromResources() {
        MemoryUserDao memoryUserDao = new MemoryUserDao(new ArrayList<>());

        int loaded = memoryUserDao.fromResources();
        List<User> users = memoryUserDao.findAll();

        Set<Long> existingIds = findAll().stream()
                .map(User::id)
                .collect(Collectors.toSet());

        long maxId = existingIds.stream()
                .max(Comparator.naturalOrder())
                .orElse(0L);

        String query = "INSERT INTO users (id, name, surname, email, gender, birthdate, active, role) " +
                "VALUES (?, ?, ?, ?, ?::gender_type, ?, ?, ?::role_type)";

        for (User user : users) {
            if (existingIds.contains(user.id())) {
                loaded--;
                continue;
            }

            maxId = Math.max(user.id(), maxId);

            jdbcOperations.update(
                    query,
                    user.id(),
                    user.name(),
                    user.surname(),
                    user.email(),
                    user.gender().name(),
                    Date.valueOf(user.birthdate()),
                    user.active(),
                    user.role().name()
            );
        }

        String updateIdSeqQuery = "SELECT setval('users_id_seq', ?)";
        jdbcOperations.queryForObject(updateIdSeqQuery, Long.class, maxId);

        return loaded;
    }
}
