package sk.upjs.ics.attendances;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventResultSetExtractor;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserResultSetExtractor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresAttendanceDao implements AttendanceDao {
    private final JdbcOperations jdbcOperations;

    public PostgresAttendanceDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void attend(long eventId, long studentId) {
        String query = "INSERT INTO attendances (event_id, student_id) VALUES (?, ?)";
        jdbcOperations.update(query, eventId, studentId);
    }

    @Override
    public boolean isAttended(long eventId, long studentId) {
        String query = "SELECT EXISTS(SELECT * FROM attendances WHERE event_id = ? AND student_id = ?)";
        Boolean attended = jdbcOperations.queryForObject(query, Boolean.class, eventId, studentId);
        if (attended == null) {
            throw new IllegalStateException("Failed to check for attendance");
        }
        return attended;
    }

    @Override
    public List<User> findStudentsByEventId(long eventId) {
        String query = 
                "SELECT " +
                "    u.id AS id, " +
                "    u.name AS name, " +
                "    u.surname AS surname, " +
                "    u.email AS email, " +
                "    u.gender AS gender, " +
                "    u.birthdate AS birthdate, " +
                "    u.active AS active, " +
                "    u.role AS role " +
                "FROM attendances a " +
                "         INNER JOIN users u ON u.id = a.student_id " +
                "WHERE a.event_id = ?";

        return jdbcOperations.query(query, UserResultSetExtractor.usersExtractor(), eventId);
    }

    @Override
    public List<Event> findEventsByStudentId(long studentId) {
        String query = 
                "SELECT e.id                AS e_id, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.course_id " +
                "           ELSE cl.course_id " +
                "           END             AS course_id, " +
                "       e.class_id          AS e_class_id, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.room_id " +
                "           ELSE cl.room_id " +
                "           END             AS room_id, " +
                "       e.date              AS e_date, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.starts_at " +
                "           ELSE cl.starts_at " +
                "           END             AS e_start_at, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.ends_at " +
                "           ELSE cl.ends_at " +
                "           END             AS e_ends_at, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.type::varchar " +
                "           ELSE cl.type::varchar " +
                "           END             AS e_type, " +
                "       e.canceled          AS e_canceled, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.description " +
                "           ELSE cl.description " +
                "           END             AS e_description, " +
                "       CASE " +
                "           WHEN e.class_id IS NULL THEN se.capacity " +
                "           ELSE cl.capacity " +
                "           END             AS e_capacity, " +
                " " +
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
                " " +
                "       cl.id               AS cl_id, " +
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
                " " +
                "       r.id                AS r_id, " +
                "       r.code              AS r_code, " +
                "       r.location          AS r_location, " +
                "       r.capacity          AS r_capacity " +
                " " +
                "FROM attendances a " +
                "         INNER JOIN events e ON e.id = a.event_id " +
                "         LEFT JOIN special_events se ON se.event_id = e.id " +
                "         LEFT JOIN classes cl ON cl.id = e.class_id " +
                "         LEFT JOIN courses c ON c.id IN (se.course_id, cl.course_id) " +
                "         LEFT JOIN rooms r ON r.id IN (se.room_id, cl.room_id) " +
                "WHERE a.student_id = ?";

        return jdbcOperations.query(query, EventResultSetExtractor.eventsExtractor(), studentId);
    }

    @Override
    public Map<Long, Integer> countAbsencesByUserIdAndClassIdIn(long userId, Long[] classIds) {
        String query =
                "SELECT cl.id AS id, " +
                        "       COUNT(e.id) FILTER (WHERE a.event_id IS NULL) AS absences " +
                        "FROM classes cl " +
                        "         JOIN classes_memberships clm ON clm.class_id = cl.id " +
                        "         LEFT JOIN events e " +
                        "                   ON e.class_id = cl.id " +
                        "                       AND e.date <= CURRENT_DATE " +
                        "                       AND e.canceled = FALSE " +
                        "         LEFT JOIN attendances a " +
                        "                   ON a.event_id = e.id " +
                        "                       AND a.student_id = clm.user_id " +
                        "WHERE clm.user_id = ? " +
                        "  AND cl.id = ANY (?) " +
                        "GROUP BY cl.id";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, Integer> absencesMap = new HashMap<>();
                    while (rs.next()) {
                        long id = rs.getLong("id");
                        int absences = rs.getInt("absences");

                        absencesMap.put(id, absences);
                    }
                    return absencesMap;
                },
                userId,
                classIds
        );
    }

    @Override
    public void unattend(long eventId, long studentId) {
        String query = "DELETE FROM attendances WHERE event_id = ? AND student_id = ?";
        jdbcOperations.update(query, eventId, studentId);
    }
}
