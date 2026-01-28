package sk.upjs.ics.ui.courses;

import sk.upjs.ics.yearenrollments.YearEnrollment;

import java.util.List;

public interface CoursesService {
    List<YearEnrollment> listYearEnrollmentsForStudent(long studentId);

    List<MyCourseItemData> listMyCourseItemDataForYearEnrollment(YearEnrollment yearEnrollment);

    YearEnrollment getCurrentYearEnrollmentForStudent(long studentId);

    List<AvailableCourseItemData> listAvailableCourseItemDataForStudent(YearEnrollment yearEnrollment);

    boolean canEditEnrollment();
}
