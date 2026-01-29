package sk.upjs.ics.yearenrollments;

import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.users.User;

import java.sql.PreparedStatement;
import java.time.Year;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresYearEnrollmentDao implements YearEnrollmentDao {
    private final JdbcOperations jdbcOperations;

    private final String selectYearEnrollmentsQuery = 
            "SELECT ye.id AS ye_id,  " +
            "       ye.academic_year AS ye_academic_year,  " +
            "       ye.student_id AS ye_student_id,  " +
            "       ye.major_id AS ye_major_id,  " +
            "       ye.year_of_study AS ye_year_of_study,  " +
            "  " +
            "       u.id AS u_id,  " +
            "       u.name AS u_name,  " +
            "       u.surname AS u_surname,  " +
            "       u.email AS u_email,  " +
            "       u.gender AS u_gender,  " +
            "       u.birthdate AS u_birthdate,  " +
            "       u.active AS u_active,  " +
            "       u.role AS u_role,  " +
            "  " +
            "       m.id AS m_id,  " +
            "       m.name AS m_name,  " +
            "       m.code AS m_code,  " +
            "       m.years_of_study AS m_years_of_study  " +
            "FROM year_enrollments ye  " +
            "LEFT JOIN users u ON u.id = ye.student_id  " +
            "LEFT JOIN majors m ON m.id = ye.major_id";

    private final ResultSetExtractor<List<YearEnrollment>> resultSetExtractor = YearEnrollmentResultSetExtractor.yearEnrollmentsExtractor();

    public PostgresYearEnrollmentDao(JdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    @Override
    public YearEnrollment create(YearEnrollment yearEnrollment) {
        if (yearEnrollment == null) {
            throw new IllegalArgumentException("Year enrollment is null");
        }
        if (yearEnrollment.id() != null) {
            throw new IllegalArgumentException("Year enrollment id is already set");
        }

        GeneratedKeyHolder keyHolder = new GeneratedKeyHolder();
        String query = "INSERT INTO year_enrollments (academic_year, student_id, major_id, year_of_study) " +
                "VALUES (?, ?, ?, ?)";
        jdbcOperations.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(query, new String[]{"id"});
            ps.setShort(1, yearEnrollment.academicYear());
            ps.setLong(2, yearEnrollment.student().id());
            ps.setLong(3, yearEnrollment.major().id());
            ps.setShort(4, yearEnrollment.yearOfStudy());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException("Failed to retrieve year enrollment id");
        }

        long id = keyHolder.getKey().longValue();
        return findById(id);
    }

    @Override
    public List<YearEnrollment> findAll() {
        return jdbcOperations.query(selectYearEnrollmentsQuery, resultSetExtractor);
    }

    @Override
    public YearEnrollment findById(long id) {
        String query = selectYearEnrollmentsQuery + " WHERE ye.id = ?";
        List<YearEnrollment> yearEnrollments = jdbcOperations.query(query, resultSetExtractor, id);
        if (yearEnrollments == null || yearEnrollments.isEmpty()) {
            throw new NotFoundException("Year enrollment with id " + id + " not found");
        }
        return yearEnrollments.getFirst();
    }

    @Override
    public List<YearEnrollment> findByStudentId(long studentId) {
        String query = selectYearEnrollmentsQuery + " WHERE ye.student_id = ?";
        List<YearEnrollment> yearEnrollments = jdbcOperations.query(query, resultSetExtractor, studentId);
        if (yearEnrollments == null) {
            throw new NotFoundException("Couldn't retrieve year enrollments with student_id " + studentId);
        }
        return yearEnrollments;
    }

    @Override
    public YearEnrollment findByStudentIdAndAcademicYear(long studentId, short academicYear) {
        String query = selectYearEnrollmentsQuery +
                " WHERE ye.student_id = ? AND ye.academic_year = ?";

        List<YearEnrollment> result = jdbcOperations.query(query, resultSetExtractor, studentId, academicYear);
        if (result == null || result.isEmpty()) {
            throw new NotFoundException("Year enrollment with student id " + studentId + " and academic year " + academicYear + " wasn't found");
        }
        return result.getFirst();
    }

    @Override
    public YearEnrollment update(YearEnrollment yearEnrollment) {
        if (yearEnrollment == null) {
            throw new IllegalArgumentException("Year enrollment is null");
        }
        if (yearEnrollment.id() == null) {
            throw new IllegalArgumentException("Year enrollment doesn't have id");
        }

        String query = "UPDATE year_enrollments SET academic_year = ?, student_id = ?, major_id = ?, year_of_study = ? WHERE id = ?";

        jdbcOperations.update(
                query,
                yearEnrollment.academicYear(),
                yearEnrollment.student().id(),
                yearEnrollment.major().id(),
                yearEnrollment.yearOfStudy(),
                yearEnrollment.id()
        );

        return findById(yearEnrollment.id());
    }

    @Override
    public void delete(long id) {
        String query = "DELETE FROM year_enrollments WHERE id = ?";
        jdbcOperations.update(query, id);
    }
}
