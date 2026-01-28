package sk.upjs.ics.ui.courses;

import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.courseenrollments.CourseWithGrade;
import sk.upjs.ics.courseenrollments.Grade;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.majorcourses.Requirement;
import sk.upjs.ics.majors.MajorService;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserService;
import sk.upjs.ics.yearenrollments.YearEnrollment;
import sk.upjs.ics.yearenrollments.YearEnrollmentService;

import java.util.*;
import java.util.stream.Collectors;

public class CoursesServiceImpl implements CoursesService {
    private final YearEnrollmentService yearEnrollmentService = Factory.INSTANCE.getYearEnrollmentService();
    private final MajorService majorService = Factory.INSTANCE.getMajorService();
    private final ClassService classService = Factory.INSTANCE.getClassService();
    private final UserService userService = Factory.INSTANCE.getUserService();
    private final CalendarService calendarService = Factory.INSTANCE.getCalendarService();

    @Override
    public List<YearEnrollment> listYearEnrollmentsForStudent(long studentId) {
        List<YearEnrollment> yearEnrollments = yearEnrollmentService.listYearEnrollmentsForStudent(studentId);
        yearEnrollments.sort(Comparator.comparing(YearEnrollment::academicYear).reversed());

        return yearEnrollments;
    }

    @Override
    public List<MyCourseItemData> listMyCourseItemDataForYearEnrollment(YearEnrollment yearEnrollment) {
        List<CourseWithGrade> coursesWithGrade = yearEnrollmentService.listCoursesWithGradesForYearEnrollment(yearEnrollment.id());

        List<Long> courseIds = coursesWithGrade.stream()
                .map(CourseWithGrade::course)
                .map(Course::id)
                .toList();

        Map<Long, Requirement> requirementByCourse = majorService.getRequirementsByCourseInAndMajor(courseIds, yearEnrollment.major().id());

        Map<Long, List<Class>> activeClassesByCourse = classService.listActiveClassesByCourseIdIn(courseIds);
        List<Long> classIds = activeClassesByCourse.values().stream()
                .flatMap(Collection::stream)
                .map(Class::id)
                .toList();
        Map<Long, List<User>> instructorsByClass = userService.listInstructorsByClassIn(classIds);
        Map<Long, Integer> takenSpotsByClass = classService.getTakenSpotsByClassIn(classIds);
        Map<Long, Boolean> isEnrolledByClass = classService.isEnrolledByClassInForUser(classIds, yearEnrollment.student().id());
        EnumMap<Semester, Boolean> canEditEnrollmentBySemester = calendarService.canEditEnrollment();

        List<MyCourseItemData> itemsData = new ArrayList<>();
        for (CourseWithGrade courseWithGrade : coursesWithGrade) {
            List<Class> activeClasses = activeClassesByCourse.get(courseWithGrade.course().id());
            List<ClassRegistrationItemData> classItemsData = new ArrayList<>();
            if (courseWithGrade.grade() == null && activeClasses != null && !activeClasses.isEmpty()) {
                for (Class cls : activeClasses) {
                    List<User> instructors = instructorsByClass.get(cls.id());
                    int takenSpots = takenSpotsByClass.get(cls.id());
                    boolean enrolled = isEnrolledByClass.get(cls.id());
                    classItemsData.add(new ClassRegistrationItemData(cls, instructors, takenSpots, enrolled));
                }
            }
            Requirement requirement = requirementByCourse.get(courseWithGrade.course().id());
            boolean canUnenroll = canEditEnrollmentBySemester.get(courseWithGrade.course().semester());

            MyCourseItemData itemData = new MyCourseItemData(courseWithGrade, classItemsData, requirement, canUnenroll);
            itemsData.add(itemData);
        }

        itemsData.sort(Comparator.comparing(MyCourseItemData::requirement));
        return itemsData;
    }

    @Override
    public YearEnrollment getCurrentYearEnrollmentForStudent(long studentId) {
        return yearEnrollmentService.getCurrentYearEnrollmentForStudent(studentId);
    }

    @Override
    public List<AvailableCourseItemData> listAvailableCourseItemDataForStudent(YearEnrollment yearEnrollment) {
        long studentId = yearEnrollment.student().id();
        long majorId = yearEnrollment.major().id();
        // list all courses for major
        List<Course> majorCourses = majorService.listCoursesForMajor(majorId);

        // remove those that cannot be enrolled (in summer semester can't enroll winter semester courses)
        EnumMap<Semester, Boolean> canEditEnrollmentBySemester = calendarService.canEditEnrollment();
        majorCourses = majorCourses.stream()
                .filter(c -> canEditEnrollmentBySemester.get(c.semester()))
                .toList();

        // already enrolled courses in that year
        List<CourseWithGrade> currentCourses = yearEnrollmentService.listCoursesWithGradesForYearEnrollment(yearEnrollment.id());
        List<Long> currentCoursesIds = currentCourses.stream()
                .map(CourseWithGrade::course)
                .map(Course::id)
                .toList();

        // list courses with grades from all previous year enrollments
        List<YearEnrollment> yearEnrollments = yearEnrollmentService.listYearEnrollmentsForStudent(studentId);
        List<Long> yearEnrollmentIds = yearEnrollments.stream()
                .map(YearEnrollment::id)
                .filter(e -> !e.equals(yearEnrollment.id()))
                .toList();
        List<CourseWithGrade> prevCourses = yearEnrollmentService.listCoursesWithGradesForYearEnrollmentIn(yearEnrollmentIds);

        // from previous courses filter not completed courses
        Set<Grade> completedGrades = Set.of(Grade.A, Grade.B, Grade.C, Grade.D, Grade.E, Grade.ABS);
        Set<Long> completedCoursesIds = prevCourses.stream()
                .filter(c -> c.grade() != null && completedGrades.contains(c.grade()))
                .map(CourseWithGrade::course)
                .map(Course::id)
                .collect(Collectors.toSet());

        // from all major courses remove all courses that was already enrolled on current year or completed in previous years
        List<Course> availableCourses = majorCourses.stream()
                .filter(c -> !currentCoursesIds.contains(c.id()) && !completedCoursesIds.contains(c.id()))
                .toList();

        List<Long> courseIds = availableCourses.stream()
                .map(Course::id)
                .toList();

        Map<Long, List<User>> instructorsByCourse = userService.listInstructorsByCourseIn(courseIds);
        Map<Long, List<Integer>> recommendedYearsByCourse = majorService.listRecommendedYearsByCourseIn(courseIds);
        Map<Long, Requirement> requirementByCourse = majorService.getRequirementsByCourseInAndMajor(courseIds, majorId);

        List<AvailableCourseItemData> itemsData = new ArrayList<>();
        for (Course course : availableCourses) {
            List<User> instructors = instructorsByCourse.get(course.id());
            List<Integer> recommendedYears = recommendedYearsByCourse.get(course.id());
            Requirement requirement = requirementByCourse.get(course.id());

            AvailableCourseItemData itemData = new AvailableCourseItemData(course, instructors, recommendedYears, requirement);
            itemsData.add(itemData);
        }
        return itemsData;
    }

    @Override
    public boolean canEditEnrollment() {
        for (boolean b : calendarService.canEditEnrollment().values()) {
            if (b) return true;
        }
        return false;
    }
}
