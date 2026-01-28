package sk.upjs.ics.eventregistration;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.events.EventResultSetExtractor;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.sql.Date;
import java.time.LocalDate;
import java.util.*;

public class PostgresEventRegistrationDao implements EventRegistrationDao {
    private final JdbcOperations jdbcOperations;

    public PostgresEventRegistrationDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public void enrollWithStatus(long eventId, long userId, RegistrationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is null");
        }

        String query = "INSERT INTO event_registrations (user_id, special_event_id, registered_at, status) " +
                "VALUES (?, ?, ?, ?::registration_status_type)";
        jdbcOperations.update(
                query,
                userId,
                eventId,
                Date.valueOf(LocalDate.now()),
                status.name()
        );
    }

    @Override
    public List<User> findRegisteredUsersByEventIdAndRole(long eventId, Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is null");
        }

        String query =
                "SELECT " +
                        "    u.id AS u_id, " +
                        "    u.name AS u_name, " +
                        "    u.surname AS u_surname, " +
                        "    u.email AS u_email, " +
                        "    u.gender AS u_gender, " +
                        "    u.birthdate AS u_birthdate, " +
                        "    u.active AS u_active, " +
                        "    u.role AS u_role " +
                        "FROM event_registrations er " +
                        "         LEFT JOIN users u ON u.id = er.user_id " +
                        "WHERE er.special_event_id = ? AND u.role = ?::role_type AND er.status = 'REGISTERED'";

        return jdbcOperations.query(
                query,
                rs -> {
                    List<User> students = new ArrayList<>();
                    while (rs.next()) {
                        User student = User.fromResultSet(rs, "u_");
                        students.add(student);
                    }
                    return students;
                },
                eventId,
                role.name()
        );
    }

    @Override
    public List<Event> findEventsByUserIdAndStatus(long studentId, RegistrationStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is null");
        }

        String query =
                "SELECT  " +
                        "    e.id AS e_id,  " +
                        "    se.course_id AS course_id,  " +
                        "    e.class_id AS e_class_id,  " +
                        "    se.room_id AS room_id,  " +
                        "    e.date AS e_date,  " +
                        "    se.starts_at AS e_start_at,  " +
                        "    se.ends_at AS e_ends_at,  " +
                        "    se.type::varchar AS e_type,  " +
                        "    e.canceled AS e_canceled,  " +
                        "    se.description AS e_description,  " +
                        "    se.capacity AS e_capacity,  " +
                        "  " +
                        "    c.id                AS c_id,  " +
                        "    c.name              AS c_name,  " +
                        "    c.code              AS c_code,  " +
                        "    c.credits           AS c_credits,  " +
                        "    c.semester          AS c_semester,  " +
                        "    c.completion        AS c_completion,  " +
                        "    c.lecture_hours     AS c_lecture_hours,  " +
                        "    c.practice_hours    AS c_practice_hours,  " +
                        "    c.seminar_hours     AS c_seminar_hours,  " +
                        "    c.lecture_absences  AS c_lecture_absences,  " +
                        "    c.practice_absences AS c_practice_absences,  " +
                        "    c.seminar_absences  AS c_seminar_absences,  " +
                        "  " +
                        "    cl.id          AS cl_id,  " +
                        "    cl.course_id   AS cl_course_id,  " +
                        "    cl.room_id     AS cl_room_id,  " +
                        "    cl.type        AS cl_type,  " +
                        "    cl.day_of_week AS cl_day_of_week,  " +
                        "    cl.starts_at   AS cl_starts_at,  " +
                        "    cl.ends_at     AS cl_ends_at,  " +
                        "    cl.valid_from  AS cl_valid_from,  " +
                        "    cl.valid_to    AS cl_valid_to,  " +
                        "    cl.description AS cl_description,  " +
                        "    cl.capacity    AS cl_capacity,  " +
                        "  " +
                        "    r.id       AS r_id,  " +
                        "    r.code     AS r_code,  " +
                        "    r.location AS r_location,  " +
                        "    r.capacity AS r_capacity  " +
                        "FROM event_registrations er  " +
                        "         LEFT JOIN events e  " +
                        "                   ON e.id = er.special_event_id  " +
                        "         LEFT JOIN special_events se  " +
                        "                   ON se.event_id = e.id  " +
                        "         LEFT JOIN classes cl  " +
                        "                   ON cl.id = e.class_id  " +
                        "         LEFT JOIN courses c  " +
                        "                   ON c.id IN (se.course_id, cl.course_id)  " +
                        "         LEFT JOIN rooms r  " +
                        "                   ON r.id IN (se.room_id, cl.room_id)  " +
                        "WHERE er.user_id = ? AND er.status = ?::registration_status_type";

        return jdbcOperations.query(
                query,
                EventResultSetExtractor.eventsExtractor(),
                studentId,
                status.name()
        );
    }

    @Override
    public int getPositionInLine(long studentId, long eventId) {
        String query =
                "SELECT COUNT(*) " +
                        "FROM event_registrations er " +
                        "         JOIN event_registrations me " +
                        "              ON me.user_id = ? " +
                        "                  AND me.special_event_id = ? " +
                        "WHERE er.status = 'WAITLISTED' " +
                        "  AND er.special_event_id = me.special_event_id " +
                        "  AND er.registered_at <= me.registered_at";
        Integer position = jdbcOperations.queryForObject(query, Integer.class, studentId, eventId);
        if (position == null) {
            throw new NotFoundException("Couldn't define position in line");
        }
        return position;
    }

    @Override
    public Long findNextWaitlistedUserId(long eventId) {
        String query = "SELECT user_id FROM event_registrations " +
                "WHERE special_event_id = ? AND status = 'WAITLISTED' " +
                "ORDER BY registered_at LIMIT 1";

        return jdbcOperations.query(
                query,
                rs -> rs.next() ? rs.getLong("user_id") : null,
                eventId
        );
    }

    @Override
    public RegistrationStatus getRegistrationStatus(long eventId, long userId) {
        String query = "SELECT status FROM event_registrations WHERE user_id = ? AND special_event_id = ?";
        return jdbcOperations.queryForObject(query, RegistrationStatus.class, userId, eventId);
    }

    @Override
    public Map<Long, Integer> countRegisteredByEventIdIn(Long[] eventIds) {
        if (eventIds == null) {
            throw new IllegalArgumentException("Event ids is null");
        }
        if (eventIds.length == 0) {
            return new HashMap<>();
        }

        String query = "SELECT special_event_id, COUNT(user_id) count FROM event_registrations er " +
                "LEFT JOIN users u ON er.user_id = u.id " +
                "WHERE u.role = 'STUDENT' " +
                "AND status = 'REGISTERED' " +
                "AND special_event_id = ANY (?) " +
                "GROUP BY special_event_id";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, Integer> countByEventId = new HashMap<>();
                    while (rs.next()) {
                        long eventId = rs.getLong("special_event_id");
                        int count = rs.getInt("count");
                        countByEventId.put(eventId, count);
                    }
                    return countByEventId;
                },
                (Object) eventIds
        );
    }

    @Override
    public void setRegistrationStatus(RegistrationStatus status, long eventId, long userId) {
        if (status == null) {
            throw new IllegalArgumentException("Status is null");
        }

        String query = "UPDATE event_registrations SET status = ?::registration_status_type WHERE special_event_id = ? AND user_id = ?";
        jdbcOperations.update(query, status.name(), eventId, userId);
    }

    @Override
    public void unenroll(long eventId, long userId) {
        String query = "DELETE FROM event_registrations WHERE user_id = ? AND special_event_id = ?";
        jdbcOperations.update(query, userId, eventId);
    }

    // TODO implement
    @Override
    public void unenrollByUserIdCourseIdAndInterval(long userId, long courseId, LocalDate from, LocalDate to) {
        String query = 
                "DELETE " +
                "FROM event_registrations " +
                "WHERE user_id = ? " +
                "  AND special_event_id IN (SELECT e.id " +
                "                           FROM special_events se " +
                "                                    LEFT JOIN events e ON se.event_id = e.id " +
                "                           WHERE se.course_id = ? " +
                "                             AND ? <= e.date " +
                "                             AND e.date <= ?)";

        jdbcOperations.update(query, userId, courseId, from, to);
    }

    @Override
    public Map<Long, RegistrationStatus> getRegistrationStatusByEventIdInAndUserId(Long[] eventIds, long userId) {
        String query = "SELECT special_event_id, status FROM event_registrations WHERE special_event_id = ANY (?) AND user_id = ?";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, RegistrationStatus> statusByEventId = new HashMap<>();
                    while (rs.next()) {
                        long eventId = rs.getLong("special_event_id");
                        String statusValue = rs.getString("status");
                        RegistrationStatus status = null;
                        if (statusValue != null) {
                            status = RegistrationStatus.valueOf(statusValue);
                        }
                        statusByEventId.put(eventId, status);
                    }
                    return statusByEventId;
                },
                eventIds,
                userId
        );
    }
}
