package sk.upjs.ics.events;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.exceptions.NotFoundException;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.*;

public class PostgresEventDao implements EventDao {
    private final JdbcOperations jdbcOperations;

    private final String selectEventsQuery =
            "SELECT e.id                AS e_id, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.course_id " +
                    "           ELSE cl.course_id " +
                    "           END             AS course_id, " +
                    "       e.class_id          AS e_class_id, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.room_id " +
                    "           ELSE cl.room_id " +
                    "           END             AS room_id, " +
                    "       e.date              AS e_date, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.starts_at " +
                    "           ELSE cl.starts_at " +
                    "           END             AS e_start_at, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.ends_at " +
                    "           ELSE cl.ends_at " +
                    "           END             AS e_ends_at, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.type::varchar " +
                    "           ELSE cl.type::varchar " +
                    "           END             AS e_type, " +
                    "       e.canceled          AS e_canceled, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.description " +
                    "           ELSE cl.description " +
                    "           END             AS e_description, " +
                    "       CASE e.class_id IS NULL " +
                    "           WHEN TRUE THEN se.capacity " +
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
                    "FROM events e " +
                    "         LEFT JOIN special_events se ON se.event_id = e.id " +
                    "         LEFT JOIN classes cl ON cl.id = e.class_id " +
                    "         LEFT JOIN courses c ON c.id IN (se.course_id, cl.course_id) " +
                    "         LEFT JOIN rooms r ON r.id IN (se.room_id, cl.room_id)";

    private final ResultSetExtractor<List<Event>> resultSetExtractor = EventResultSetExtractor.eventsExtractor();

    public PostgresEventDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Event create(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event is null");
        }
        if (event.id() != null) {
            throw new IllegalArgumentException("Event id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO events (class_id, date, canceled) " +
                "VALUES (?, ?, ?)";

        boolean specialEvent = event.category().equals(EventCategory.SPECIAL);
        Long classId;
        if (!specialEvent) {
            classId = event.cls().id();
        } else {
            classId = null;
        }
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setObject(1, classId);
            ps.setDate(2, Date.valueOf(event.date()));
            ps.setBoolean(3, event.canceled());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve event id");
        }
        long id = keyHolder.getKey().longValue();

        if (specialEvent) {
            String specialEventQuery = "INSERT INTO special_events (event_id, course_id, room_id, starts_at, ends_at, type, description, capacity) " +
                    "VALUES (?, ?, ?, ?, ?, ?::special_event_type, ?, ?)";
            jdbcOperations.update(
                    specialEventQuery,
                    id,
                    event.course().id(),
                    event.room().id(),
                    Time.valueOf(event.startsAt()),
                    Time.valueOf(event.endsAt()),
                    event.type().name(),
                    event.description(),
                    event.capacity()
            );
        }

        return findById(id);
    }

    @Override
    public void createAll(Collection<Event> events) {
        String query = "INSERT INTO events (class_id, date, canceled) VALUES (?, ?, ?)";
        List<Object[]> batchArgs = events.stream()
                .map(e -> new Object[]{
                        e.cls().id(),
                        e.date(),
                        e.canceled()
                })
                .toList();

        jdbcOperations.batchUpdate(query, batchArgs);
    }

    @Override
    public List<Event> findAll() {
        return jdbcOperations.query(selectEventsQuery, resultSetExtractor);
    }

    @Override
    public Event findById(long id) {
        String query = selectEventsQuery + " WHERE e.id = ?";
        List<Event> events = jdbcOperations.query(query, resultSetExtractor, id);
        if (events == null || events.isEmpty()) {
            throw new NotFoundException("Event with id " + id + " not found");
        }
        return events.getFirst();
    }

    @Override
    public List<Event> findByUserIdAndCategory(long userId, EventCategory category) {
        String query = selectEventsQuery +
                "LEFT JOIN classes_memberships cm ON cm.class_id = cl.id " +
                "LEFT JOIN event_registrations er ON er.special_event_id = e.id " +
                "WHERE ? IN (cm.user_id, er.user_id)";

        if (category == null) {
            return jdbcOperations.query(query, resultSetExtractor, userId);
        }
        if (category.equals(EventCategory.CLASS)) {
            query += " AND e.class_id IS NOT NULL";
        }
        if (category.equals(EventCategory.SPECIAL)) {
            query += " AND e.class_id IS NULL";
        }

        return jdbcOperations.query(query, resultSetExtractor, userId);
    }

    @Override
    public List<Event> findByUserIdAndDateBetween(long userId, LocalDate fromDate, LocalDate toDate) {
        return findByUserIdAndDateBetweenAndCategory(userId, fromDate, toDate, null);
    }

    @Override
    public List<Event> findByUserIdAndDateBetweenAndCategory(long userId, LocalDate fromDate, LocalDate toDate, EventCategory category) {
        if (fromDate == null) {
            throw new IllegalArgumentException("From date is null");
        }
        if (toDate == null) {
            throw new IllegalArgumentException("To date is null");
        }

        String query = selectEventsQuery +
                "LEFT JOIN classes_memberships cm ON cm.class_id = cl.id " +
                "LEFT JOIN event_registrations er ON er.special_event_id = e.id " +
                "WHERE ? IN (cm.user_id, er.user_id) AND e.date BETWEEN ? AND ?";
        if (category == null) {
            return jdbcOperations.query(query, resultSetExtractor, userId, Date.valueOf(fromDate), Date.valueOf(toDate));
        }
        if (category.equals(EventCategory.CLASS)) {
            query += " AND e.class_id IS NOT NULL";
        }
        if (category.equals(EventCategory.SPECIAL)) {
            query += " AND e.class_id IS NULL";
        }

        return jdbcOperations.query(query, resultSetExtractor, userId, Date.valueOf(fromDate), Date.valueOf(toDate));
    }

    @Override
    public List<Event> findRegisteredByUserIdAndDateBetweenAndCategory(long userId, LocalDate fromDate, LocalDate toDate, EventCategory category) {
        if (fromDate == null) {
            throw new IllegalArgumentException("From date is null");
        }
        if (toDate == null) {
            throw new IllegalArgumentException("To date is null");
        }

        String query = selectEventsQuery +
                "LEFT JOIN classes_memberships cm ON cm.class_id = cl.id " +
                "LEFT JOIN event_registrations er ON er.special_event_id = e.id " +
                "WHERE ? IN (cm.user_id, er.user_id) AND er.status = 'REGISTERED' AND e.date BETWEEN ? AND ?";
        if (category == null) {
            return jdbcOperations.query(query, resultSetExtractor, userId, Date.valueOf(fromDate), Date.valueOf(toDate));
        }
        if (category.equals(EventCategory.CLASS)) {
            query += " AND e.class_id IS NOT NULL";
        }
        if (category.equals(EventCategory.SPECIAL)) {
            query += " AND e.class_id IS NULL";
        }

        return jdbcOperations.query(query, resultSetExtractor, userId, Date.valueOf(fromDate), Date.valueOf(toDate));
    }

    @Override
    public List<Event> findByUserIdAndWeekContainsDate(long userId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date is null");
        }

        String query = selectEventsQuery +
                "LEFT JOIN classes_memberships cm ON cm.class_id = cl.id " +
                "LEFT JOIN event_registrations er ON er.special_event_id = e.id " +
                "WHERE ? IN (cm.user_id, er.user_id) " +
                "AND er.status = 'REGISTERED' " +
                "AND date_trunc('week', e.date::timestamp) = date_trunc('week', ?::timestamp)";
        return jdbcOperations.query(query, resultSetExtractor, userId, date);
    }

    @Override
    public List<Event> findSpecialByCourseIdInAndDateAfter(Long[] courseIds, LocalDate date) {
        String query = selectEventsQuery + " WHERE e.class_id IS NULL AND se.course_id = ANY (?) AND e.date >= ?";
        return jdbcOperations.query(query, resultSetExtractor, courseIds, date);
    }

    @Override
    public Event update(Event event) {
        if (event == null) {
            throw new IllegalArgumentException("Event is null");
        }
        if (event.id() == null) {
            throw new IllegalArgumentException("Event doesn't have id");
        }

        String query = "UPDATE events SET class_id = ?, date = ?, canceled = ? WHERE id = ?";

        boolean specialEvent = event.cls() == null;
        Long classId = null;
        if (!specialEvent) {
            classId = event.cls().id();
        }
        jdbcOperations.update(
                query,
                classId,
                event.date(),
                event.canceled(),
                event.id()
        );

        if (specialEvent) {
            String specialEventQuery = "UPDATE special_events SET course_id = ?, room_id = ?, " +
                    "starts_at = ?, ends_at = ?, type = ?::special_event_type, description = ?, capacity = ? WHERE event_id = ?";
            jdbcOperations.update(
                    specialEventQuery,
                    event.course().id(),
                    event.room().id(),
                    Time.valueOf(event.startsAt()),
                    Time.valueOf(event.endsAt()),
                    event.type().name(),
                    event.description(),
                    event.capacity(),
                    event.id()
            );
        }

        return findById(event.id());
    }

    @Override
    public void delete(long id) {
        String specialEventQuery = "DELETE FROM special_events WHERE event_id = ?";
        String query = "DELETE FROM events WHERE id = ?";
        jdbcOperations.update(specialEventQuery, id);
        jdbcOperations.update(query, id);
    }

    @Override
    public void deleteByClassId(long classId) {
        String query = "DELETE FROM events WHERE class_id = ?";
        jdbcOperations.update(query, classId);
    }
}
