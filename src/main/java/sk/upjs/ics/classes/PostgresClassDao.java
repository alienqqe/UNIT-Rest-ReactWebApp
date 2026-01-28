package sk.upjs.ics.classes;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.users.User;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.LocalDate;
import java.util.*;

public class PostgresClassDao implements ClassDao {
    private final JdbcOperations jdbcOperations;

    private final String selectClassesQuery =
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
            "FROM classes cl " +
            "         LEFT JOIN courses c ON c.id = cl.course_id " +
            "         LEFT JOIN rooms r ON r.id = cl.room_id";

    private final ResultSetExtractor<List<Class>> resultSetExtractor = ClassResultSetExtractor.classesExtractor();

    public PostgresClassDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Class create(Class cls) {
        if (cls == null) {
            throw new IllegalArgumentException("Class is null");
        }
        if (cls.id() != null) {
            throw new IllegalArgumentException("Class id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO classes (course_id, room_id, type, day_of_week, starts_at, ends_at, valid_from, valid_to, description, capacity) " +
                "VALUES (?, ?, ?::class_type, ?::day_of_week_type, ?, ?, ?, ?, ?, ?)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setLong(1, cls.course().id());
            ps.setLong(2, cls.room().id());
            ps.setString(3, cls.type().name());
            ps.setString(4, cls.dayOfWeek().name());
            ps.setTime(5, Time.valueOf(cls.startsAt()));
            ps.setTime(6, Time.valueOf(cls.endsAt()));
            ps.setDate(7, Date.valueOf(cls.validFrom()));
            ps.setDate(8, Date.valueOf(cls.validTo()));
            ps.setString(9, cls.description());
            ps.setInt(10, cls.capacity());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve class id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<Class> findAll() {
        return jdbcOperations.query(selectClassesQuery, resultSetExtractor);
    }

    @Override
    public Class findById(long id) {
        String query = selectClassesQuery + " WHERE cl.id = ?";
        List<Class> classes = jdbcOperations.query(query, resultSetExtractor, id);
        if (classes == null || classes.isEmpty()) {
            throw new NotFoundException("Class with id " + id + " not found");
        }
        return classes.getFirst();
    }

    @Override
    public List<Class> findByCourseId(long courseId) {
        String query = selectClassesQuery + " WHERE course_id = ?";
        return jdbcOperations.query(query, resultSetExtractor, courseId);
    }

    @Override
    public Map<Long, List<Class>> findClassesByCourseIdInAndInterval(Long[] courseIds, LocalDate from, LocalDate to) {
        String query = selectClassesQuery +
                " WHERE cl.course_id = ANY (?) AND cl.valid_from >= ? AND cl.valid_to <= ?";

        return jdbcOperations.query(
                query,
                rs -> {
                    Map<Long, List<Class>> classesByCourseId = new HashMap<>();
                    while (rs.next()) {
                        long courseId = rs.getLong("c_id");
                        List<Class> classes = classesByCourseId.computeIfAbsent(courseId, k -> new ArrayList<>());

                        Class cls = Class.fromResultSet(rs, "cl_");
                        classes.add(cls);
                    }
                    return classesByCourseId;
                },
                courseIds,
                from,
                to
        );
    }

    @Override
    public Class update(Class cls) {
        if (cls == null) {
            throw new IllegalArgumentException("Class is null");
        }
        if (cls.id() == null) {
            throw new IllegalArgumentException("Class doesn't have id");
        }

        String query = "UPDATE classes SET course_id = ?, room_id = ?, type = ?::class_type, " +
                "day_of_week = ?::day_of_week_type, starts_at = ?, ends_at = ?, valid_from = ?, " +
                "valid_to = ?, description = ?, capacity = ? WHERE id = ?";

        jdbcOperations.update(
                query,
                cls.course().id(),
                cls.room() == null ? null : cls.room().id(),
                cls.type().name(),
                cls.dayOfWeek().name(),
                Time.valueOf(cls.startsAt()),
                Time.valueOf(cls.endsAt()),
                Date.valueOf(cls.validFrom()),
                Date.valueOf(cls.validTo()),
                cls.description(),
                cls.capacity(),
                cls.id()
        );

        return findById(cls.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM classes WHERE id = ?";
        jdbcOperations.update(query, id);
    }
}
