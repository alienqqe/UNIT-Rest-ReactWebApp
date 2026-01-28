package sk.upjs.ics.classesmemberships;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassResultSetExtractor;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserResultSetExtractor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresClassMembershipDao implements ClassMembershipDao {
    private final JdbcOperations jdbcOperations;

    public PostgresClassMembershipDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void enroll(long userId, long classId) {
        String query = "INSERT INTO classes_memberships (user_id, class_id) VALUES (?, ?)";
        jdbcOperations.update(query, userId, classId);
    }

    @Override
    public boolean isEnrolled(long userId, long classId) {
        String query = "SELECT EXISTS(SELECT * FROM classes_memberships WHERE user_id = ? AND class_id = ?)";
        Boolean enrolled = jdbcOperations.queryForObject(query, Boolean.class, userId, classId);
        if (enrolled == null) {
            throw new IllegalStateException("Failed to check for enrollment");
        }
        return enrolled;
    }

    @Override
    public List<Class> findClassesByUserId(long userId) {
        String query =
                "SELECT cl.id               AS cl_id, " +
                        "       cl.course_id        AS cl_course_id, " +
                        "       cl.room_id          AS cl_room_id, " +
                        "       cl.type             AS cl_type, " +
                        "       cl.day_of_week      AS cl_day_of_week, " +
                        "       cl.starts_at        AS cl_starts_at, " +
                        "       cl.ends_at          AS cl_ends_at, " +
                        "       cl.valid_from       AS cl_valid_from, " +
                        "       cl.valid_to         AS cl_valid_to, " +
                        "       cl.description      AS cl_description, " +
                        "       cl.capacity         AS cl_capacity, " +
                        "       c.id                AS c_id, " +
                        "       c.name              AS c_name, " +
                        "       c.code              AS c_code, " +
                        "       c.credits           AS c_credits, " +
                        "       c.semester          AS c_semester, " +
                        "       c.completion        AS c_completion, " +
                        "       c.lecture_hours     AS c_lecture_hours, " +
                        "       c.practice_hours    AS c_practice_hours, " +
                        "       c.seminar_hours     AS c_seminar_hours, " +
                        "       c.lecture_absences  AS c_lecture_absences, " +
                        "       c.practice_absences AS c_practice_absences, " +
                        "       c.seminar_absences  AS c_seminar_absences, " +
                        "       r.id                AS r_id, " +
                        "       r.code              AS r_code, " +
                        "       r.location          AS r_location, " +
                        "       r.capacity          AS r_capacity " +
                        " FROM classes_memberships cm " +
                        " INNER JOIN classes cl ON cl.id = cm.class_id " +
                        "         LEFT JOIN courses c ON c.id = cl.course_id " +
                        "         LEFT JOIN rooms r ON r.id = cl.room_id " +
                        "WHERE user_id = ?";

        return jdbcOperations.query(query, ClassResultSetExtractor.classesExtractor(), userId);
    }

    @Override
    public List<User> findUsersByClassIdAndRole(long classId, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is null");
        }

        String query =
                "SELECT " +
                        "    u.id AS id,  " +
                        "    u.name AS name,  " +
                        "    u.surname AS surname,  " +
                        "    u.email AS email,  " +
                        "    u.gender AS gender,  " +
                        "    u.birthdate AS birthdate,  " +
                        "    u.active AS active,  " +
                        "    u.role AS role " +
                        "FROM classes_memberships cm " +
                        "         INNER JOIN users u ON u.id = cm.user_id " +
                        "WHERE cm.class_id = ? AND u.role = ?::role_type";

        return jdbcOperations.query(query, UserResultSetExtractor.usersExtractor(), classId, role.name());
    }

    @Override
    public Map<Long, List<User>> findUsersByClassIdInAndRole(Long[] classIds, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is null");
        }

        String query =
                "SELECT " +
                        "    u.id AS u_id,  " +
                        "    u.name AS u_name,  " +
                        "    u.surname AS u_surname,  " +
                        "    u.email AS u_email,  " +
                        "    u.gender AS u_gender,  " +
                        "    u.birthdate AS u_birthdate,  " +
                        "    u.active AS u_active,  " +
                        "    u.role AS u_role, " +
                        "    cm.class_id AS cm_class_id " +
                        "FROM classes_memberships cm " +
                        "         INNER JOIN users u ON u.id = cm.user_id " +
                        "WHERE cm.class_id = ANY (?) AND u.role = ?::role_type";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<User>> usersByClassId = new HashMap<>();

                    Map<Long, User> processesUsers = new HashMap<>();
                    while (rs.next()) {
                        long classId = rs.getLong("cm_class_id");
                        List<User> users = usersByClassId.get(classId);
                        if (users == null) {
                            users = new ArrayList<>();
                            usersByClassId.put(classId, users);
                        }

                        long userId = rs.getLong("u_id");
                        User user = processesUsers.get(userId);
                        if (user == null) {
                            user = User.fromResultSet(rs, "u_");
                            processesUsers.put(userId, user);
                        }

                        users.add(user);
                    }
                    return usersByClassId;
                },
                classIds,
                role.name());
    }

    @Override
    public Map<Long, Integer> countTakenSpotsByClassIdIn(Long[] classIds) {
        String query = "SELECT cm.class_id AS class_id, COUNT(user_id) AS taken_spots FROM classes_memberships cm " +
                "LEFT JOIN users u ON cm.user_id = u.id " +
                "WHERE u.role = 'STUDENT' " +
                "AND cm.class_id = ANY (?) " +
                "GROUP BY cm.class_id ";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, Integer> takenSpotsByClassId = new HashMap<>();
                    for (long classId : classIds) {
                        takenSpotsByClassId.put(classId, 0);
                    }
                    while (rs.next()) {
                        long classId = rs.getLong("class_id");
                        int takenSpots = rs.getInt("taken_spots");
                        takenSpotsByClassId.put(classId, takenSpots);
                    }
                    return takenSpotsByClassId;
                },
                (Object) classIds
        );
    }

    @Override
    public Map<Long, Boolean> findEnrollmentByClassIdInAndUserId(Long[] classIds, long userId) {
        String query = "SELECT class_id FROM classes_memberships " +
                "WHERE class_id = ANY (?) AND user_id = ?";
        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, Boolean> enrollmentByClassId = new HashMap<>();
                    for (long classId : classIds) {
                        enrollmentByClassId.put(classId, false);
                    }
                    while (rs.next()) {
                        long classId = rs.getLong("class_id");
                        enrollmentByClassId.put(classId, true);
                    }
                    return enrollmentByClassId;
                },
                classIds,
                userId
        );
    }

    @Override
    public void unenroll(long userId, long classId) {
        String query = "DELETE FROM classes_memberships WHERE user_id = ? AND class_id = ?";
        jdbcOperations.update(query, userId, classId);
    }

    @Override
    public void unenrollByUserIdCourseIdAndInterval(long userId, long courseId, LocalDate from, LocalDate to) {
        String query = "DELETE " +
                "FROM classes_memberships " +
                "WHERE user_id = ? " +
                "  AND class_id IN (SELECT cl.id " +
                "                   FROM classes cl " +
                "                            LEFT JOIN courses c ON cl.course_id = c.id " +
                "                   WHERE c.id = ? " +
                "                     AND cl.valid_from >= ? " +
                "                     AND cl.valid_to <= ?)";

        jdbcOperations.update(query, userId, courseId, from, to);
    }
}
