package sk.upjs.ics.yearenrollments;

import java.util.List;

public interface YearEnrollmentDao {
    YearEnrollment create(YearEnrollment yearEnrollment);

    List<YearEnrollment> findAll();

    YearEnrollment findById(long id);

    List<YearEnrollment> findByStudentId(long studentId);

    YearEnrollment findByStudentIdAndAcademicYear(long studentId, short academicYear);

    YearEnrollment update(YearEnrollment yearEnrollment);

    void delete(long id);
}
