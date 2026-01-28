package sk.upjs.ics.majors;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.exceptions.NotFoundException;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

public class PostgresMajorDao implements MajorDao {
    private final JdbcOperations jdbcOperations;

    private final String selectMajorsQuery = "SELECT id, name, code, years_of_study FROM majors";

    private final ResultSetExtractor<List<Major>> resultSetExtractor = rs -> {
        List<Major> majors = new ArrayList<>();
        while (rs.next()) {
            Major major = Major.fromResultSet(rs);
            majors.add(major);
        }
        return majors;
    };

    public PostgresMajorDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public Major create(Major major) {
        if (major == null) {
            throw new IllegalArgumentException("Major is null");
        }
        if (major.id() != null) {
            throw new IllegalArgumentException("Major id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO majors (name, code, years_of_study) " +
                "VALUES (?, ?, ?)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setString(1, major.name());
            ps.setString(2, major.code());
            ps.setShort(3, major.yearsOfStudy());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve major id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<Major> findAll() {
        return jdbcOperations.query(selectMajorsQuery, resultSetExtractor);
    }

    @Override
    public Major findById(long id) {
        String query = selectMajorsQuery + " WHERE id = ?";
        List<Major> majors = jdbcOperations.query(query, resultSetExtractor, id);
        if (majors == null || majors.isEmpty()) {
            throw new NotFoundException("Major with id " + id + " not found");
        }
        return majors.getFirst();
    }

    @Override
    public Major update(Major major) {
        if (major == null) {
            throw new IllegalArgumentException("Major is null");
        }
        if (major.id() == null) {
            throw new IllegalArgumentException("Major doesn't have id");
        }

        String query = "UPDATE majors SET name = ?, code = ?, years_of_study = ? WHERE id = ?";

        jdbcOperations.update(
                query,
                major.name(),
                major.code(),
                major.yearsOfStudy(),
                major.id()
        );

        return findById(major.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM majors WHERE id = ?";
        jdbcOperations.update(query, id);
    }
}
