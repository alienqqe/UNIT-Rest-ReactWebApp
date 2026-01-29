package sk.upjs.ics;

import org.springframework.jdbc.core.JdbcOperations;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courseenrollments.CourseEnrollmentDao;
import sk.upjs.ics.courseenrollments.Grade;
import sk.upjs.ics.courses.*;
import sk.upjs.ics.coursesinstructors.CourseInstructorDao;
import sk.upjs.ics.coursesinstructors.PostgresCourseInstructorDao;
import sk.upjs.ics.eventregistration.EventRegistrationDao;
import sk.upjs.ics.eventregistration.RegistrationStatus;
import sk.upjs.ics.events.*;
import sk.upjs.ics.majorcourses.MajorCourseDao;
import sk.upjs.ics.majorcourses.Requirement;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.majors.MajorService;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.rooms.RoomService;
import sk.upjs.ics.security.AuthService;
import sk.upjs.ics.users.*;
import sk.upjs.ics.yearenrollments.YearEnrollment;
import sk.upjs.ics.yearenrollments.YearEnrollmentDao;
import sk.upjs.ics.yearenrollments.YearEnrollmentService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Set;

public class TestData {
    private final JdbcOperations jdbcOperations = Factory.INSTANCE.getJdbcOperations();

    public void clearTables() {
        jdbcOperations.update("TRUNCATE TABLE majors_courses, classes_memberships, courses_instructors, event_registrations, " +
                "attendances, submissions, assignments, course_enrollments, year_enrollments, " +
                "special_events, events, classes, rooms, courses, majors, users " +
                "RESTART IDENTITY CASCADE");
    }

    public void insertTestData() {
        clearTables();

        UserDao userDao = Factory.INSTANCE.getUserDao();
        AuthService authService = Factory.INSTANCE.getAuthService();
        CourseService courseService = Factory.INSTANCE.getCourseService();
        RoomService roomService = Factory.INSTANCE.getRoomService();
        MajorService majorService = Factory.INSTANCE.getMajorService();
        MajorCourseDao majorCourseDao = Factory.INSTANCE.getMajorCourseDao();
        ClassService classService = Factory.INSTANCE.getClassService();
        YearEnrollmentDao yearEnrollmentDao = Factory.INSTANCE.getYearEnrollmentDao();
        YearEnrollmentService yearEnrollmentService = Factory.INSTANCE.getYearEnrollmentService();
        CourseEnrollmentDao courseEnrollmentDao = Factory.INSTANCE.getCourseEnrollmentDao();
        EventDao eventDao = Factory.INSTANCE.getEventDao();
        EventService eventService = Factory.INSTANCE.getEventService();
        EventRegistrationDao eventRegistrationDao = Factory.INSTANCE.getEventRegistrationDao();
        CalendarService calendarService = Factory.INSTANCE.getCalendarService();
        CourseInstructorDao courseInstructorDao = new PostgresCourseInstructorDao(jdbcOperations);

        // Avoid UserService here to prevent email sending during test setup.
        User admin = userDao.create(new User(null, "Admin", "User", "admin@unit.local", Gender.UNKNOWN, LocalDate.of(1980, 1, 1), true, Role.ADMIN));
        User instructor1 = userDao.create(new User(null, "Iris", "Kovac", "iris.kovac@unit.local", Gender.FEMALE, LocalDate.of(1985, 5, 12), true, Role.INSTRUCTOR));
        User instructor2 = userDao.create(new User(null, "Martin", "Sabol", "martin.sabol@unit.local", Gender.MALE, LocalDate.of(1979, 3, 3), true, Role.INSTRUCTOR));
        User student = userDao.create(new User(null, "Anna", "Skyba", "anna.skyba@unit.local", Gender.FEMALE, LocalDate.of(2003, 4, 18), true, Role.STUDENT));
        User student2 = userDao.create(new User(null, "Lukas", "Varga", "lukas.varga@unit.local", Gender.MALE, LocalDate.of(2002, 11, 2), true, Role.STUDENT));
        User student3 = userDao.create(new User(null, "Nina", "Halas", "nina.halas@unit.local", Gender.FEMALE, LocalDate.of(2004, 1, 21), true, Role.STUDENT));

        authService.updatePasswordForUser(admin.id(), "admin123");
        authService.updatePasswordForUser(instructor1.id(), "instructor123");
        authService.updatePasswordForUser(instructor2.id(), "instructor123");
        authService.updatePasswordForUser(student.id(), "student123");
        authService.updatePasswordForUser(student2.id(), "student123");
        authService.updatePasswordForUser(student3.id(), "student123");

        Major ai = majorService.createMajor(new Major(null, "Applied Informatics", "AI", (short) 3));
        Major ds = majorService.createMajor(new Major(null, "Data Science", "DS", (short) 2));

        Room mainHall = roomService.createRoom(new Room(null, "B1-101", "Building B1", 40));
        Room lab = roomService.createRoom(new Room(null, "LAB-02", "Tech Lab", 25));
        Room auditorium = roomService.createRoom(new Room(null, "A1", "Auditorium", 120));

        Course prg1 = courseService.createCourse(new Course(
                null,
                "Programming 1",
                "PRG1",
                6,
                Semester.WINTER,
                Completion.EXAM,
                classHours(2, 2, null),
                classAbsences(2, 2, null)
        ));
        Course algorithms = courseService.createCourse(new Course(
                null,
                "Algorithms",
                "ALG",
                6,
                Semester.SUMMER,
                Completion.EXAM,
                classHours(2, 2, null),
                classAbsences(2, 2, null)
        ));
        Course databases = courseService.createCourse(new Course(
                null,
                "Databases",
                "DBS",
                5,
                Semester.SUMMER,
                Completion.EXAM,
                classHours(2, 2, null),
                classAbsences(2, 2, null)
        ));
        Course webDev = courseService.createCourse(new Course(
                null,
                "Web Development",
                "WEB",
                5,
                Semester.SUMMER,
                Completion.CONTINUOUS_WITH_EXAM,
                classHours(1, 3, null),
                classAbsences(1, 2, null)
        ));
        Course machineLearning = courseService.createCourse(new Course(
                null,
                "Machine Learning",
                "ML",
                6,
                Semester.WINTER,
                Completion.ASSESSMENT,
                classHours(2, null, 2),
                classAbsences(2, null, 1)
        ));
        Course statistics = courseService.createCourse(new Course(
                null,
                "Statistics",
                "STAT",
                5,
                Semester.WINTER,
                Completion.COMPLETION,
                classHours(2, 2, null),
                classAbsences(2, 2, null)
        ));

        majorCourseDao.create(ai.id(), prg1.id(), new Integer[]{1}, Requirement.COMPULSORY);
        majorCourseDao.create(ai.id(), algorithms.id(), new Integer[]{2}, Requirement.COMPULSORY);
        majorCourseDao.create(ai.id(), databases.id(), new Integer[]{2}, Requirement.COMPULSORY);
        majorCourseDao.create(ai.id(), webDev.id(), new Integer[]{2}, Requirement.COMPULSORY_ELECTIVE);
        majorCourseDao.create(ai.id(), machineLearning.id(), new Integer[]{3}, Requirement.ELECTIVE);
        majorCourseDao.create(ai.id(), statistics.id(), new Integer[]{2}, Requirement.ELECTIVE);

        majorCourseDao.create(ds.id(), databases.id(), new Integer[]{1}, Requirement.COMPULSORY);
        majorCourseDao.create(ds.id(), statistics.id(), new Integer[]{1}, Requirement.COMPULSORY);
        majorCourseDao.create(ds.id(), machineLearning.id(), new Integer[]{2}, Requirement.COMPULSORY_ELECTIVE);

        courseInstructorDao.enroll(prg1.id(), instructor1.id());
        courseInstructorDao.enroll(algorithms.id(), instructor1.id());
        courseInstructorDao.enroll(databases.id(), instructor1.id());
        courseInstructorDao.enroll(databases.id(), instructor2.id());
        courseInstructorDao.enroll(webDev.id(), instructor2.id());
        courseInstructorDao.enroll(machineLearning.id(), instructor2.id());
        courseInstructorDao.enroll(statistics.id(), instructor2.id());

        short currentYear = calendarService.getCurrentAcademicYear();
        short previousYear = (short) (currentYear - 1);

        YearEnrollment prevEnrollment = yearEnrollmentDao.create(new YearEnrollment(null, previousYear, student, ai, (short) 1));
        YearEnrollment currentEnrollment = yearEnrollmentDao.create(new YearEnrollment(null, currentYear, student, ai, (short) 2));

        yearEnrollmentService.enrollCourseToYearEnrollment(prg1.id(), prevEnrollment.id());
        yearEnrollmentService.enrollCourseToYearEnrollment(algorithms.id(), prevEnrollment.id());
        courseEnrollmentDao.setGrade(Grade.A, prevEnrollment.id(), prg1.id());
        courseEnrollmentDao.setGrade(Grade.FX, prevEnrollment.id(), algorithms.id());

        yearEnrollmentService.enrollCourseToYearEnrollment(databases.id(), currentEnrollment.id());
        yearEnrollmentService.enrollCourseToYearEnrollment(webDev.id(), currentEnrollment.id());

        LocalDate validFrom = LocalDate.parse("2025-09-15");
        LocalDate validTo = LocalDate.parse("2025-12-19");
        Set<LocalDate> holidays = holidayDates();

        Class dbLecture = classService.createClass(new Class(
                null,
                databases,
                mainHall,
                ClassType.LECTURE,
                DayOfWeek.FRIDAY,
                LocalTime.of(9, 0),
                LocalTime.of(10, 30),
                validFrom,
                validTo,
                "Intro to relational databases",
                30
        ));
        eventDao.deleteByClassId(dbLecture.id());
        createClassEvents(eventDao, dbLecture, holidays);

        Class webLecture = classService.createClass(new Class(
                null,
                webDev,
                mainHall,
                ClassType.LECTURE,
                DayOfWeek.TUESDAY,
                LocalTime.of(10, 0),
                LocalTime.of(11, 30),
                validFrom,
                validTo,
                "Web fundamentals",
                25
        ));
        eventDao.deleteByClassId(webLecture.id());
        createClassEvents(eventDao, webLecture, holidays);

        Class dbPractice = classService.createClass(new Class(
                null,
                databases,
                lab,
                ClassType.PRACTICE,
                DayOfWeek.WEDNESDAY,
                LocalTime.of(11, 0),
                LocalTime.of(12, 30),
                validFrom,
                validTo,
                "SQL workshop",
                2
        ));
        eventDao.deleteByClassId(dbPractice.id());
        createClassEvents(eventDao, dbPractice, holidays);

        Class webWorkshop = classService.createClass(new Class(
                null,
                webDev,
                lab,
                ClassType.PRACTICE,
                DayOfWeek.THURSDAY,
                LocalTime.of(14, 0),
                LocalTime.of(15, 30),
                validFrom,
                validTo,
                "Frontend lab",
                4
        ));
        eventDao.deleteByClassId(webWorkshop.id());
        createClassEvents(eventDao, webWorkshop, holidays);

        classService.enrollUserToClass(instructor1.id(), dbLecture.id());
        classService.enrollUserToClass(instructor1.id(), dbPractice.id());
        classService.enrollUserToClass(instructor2.id(), webLecture.id());
        classService.enrollUserToClass(instructor2.id(), webWorkshop.id());

        classService.enrollUserToClass(student.id(), dbLecture.id());
        classService.enrollUserToClass(student.id(), dbPractice.id());
        classService.enrollUserToClass(student.id(), webLecture.id());
        classService.enrollUserToClass(student.id(), webWorkshop.id());
        classService.enrollUserToClass(student2.id(), dbPractice.id());
        classService.enrollUserToClass(student2.id(), webLecture.id());
        classService.enrollUserToClass(student3.id(), webWorkshop.id());

        Event dbTest = createSpecialEvent(
                eventDao,
                databases,
                mainHall,
                LocalDate.parse("2025-10-06"),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                EventType.TEST,
                "Midterm test",
                2
        );
        Event dbExam = createSpecialEvent(
                eventDao,
                databases,
                auditorium,
                LocalDate.parse("2025-12-08"),
                LocalTime.of(11, 0),
                LocalTime.of(13, 0),
                EventType.EXAM,
                "Final exam",
                1
        );
        Event webConsult = createSpecialEvent(
                eventDao,
                webDev,
                lab,
                LocalDate.parse("2025-10-22"),
                LocalTime.of(15, 0),
                LocalTime.of(16, 0),
                EventType.CONSULTATION,
                "Project consultation",
                1
        );
        Event webTest = createSpecialEvent(
                eventDao,
                webDev,
                lab,
                LocalDate.parse("2025-12-19"),
                LocalTime.of(13, 30),
                LocalTime.of(16, 30),
                EventType.TEST,
                "Project checkpoint",
                3
        );
        Event dbWinterExam = createSpecialEvent(
                eventDao,
                databases,
                auditorium,
                LocalDate.parse("2026-01-10"),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                EventType.EXAM,
                "Winter exam term",
                2
        );
        Event webWinterExam = createSpecialEvent(
                eventDao,
                webDev,
                mainHall,
                LocalDate.parse("2026-01-15"),
                LocalTime.of(13, 0),
                LocalTime.of(15, 0),
                EventType.EXAM,
                "Winter exam term",
                2
        );

        eventRegistrationDao.enrollWithStatus(dbTest.id(), instructor1.id(), RegistrationStatus.REGISTERED);
        eventRegistrationDao.enrollWithStatus(dbExam.id(), instructor1.id(), RegistrationStatus.REGISTERED);
        eventRegistrationDao.enrollWithStatus(webConsult.id(), instructor2.id(), RegistrationStatus.REGISTERED);
        eventRegistrationDao.enrollWithStatus(webTest.id(), instructor2.id(), RegistrationStatus.REGISTERED);
        eventRegistrationDao.enrollWithStatus(dbWinterExam.id(), instructor1.id(), RegistrationStatus.REGISTERED);
        eventRegistrationDao.enrollWithStatus(webWinterExam.id(), instructor2.id(), RegistrationStatus.REGISTERED);

        eventService.registerStudentToSpecialEvent(dbTest.id(), student.id());
        eventService.registerStudentToSpecialEvent(dbExam.id(), student2.id());
        eventService.registerStudentToSpecialEvent(dbExam.id(), student.id());
        eventService.registerStudentToSpecialEvent(webConsult.id(), student3.id());
        eventService.registerStudentToSpecialEvent(webTest.id(), student2.id());
        eventService.registerStudentToSpecialEvent(dbWinterExam.id(), student.id());
    }

    public static void main(String[] args) {
        new TestData().insertTestData();
    }

    private static EnumMap<ClassType, Integer> classHours(Integer lecture, Integer practice, Integer seminar) {
        EnumMap<ClassType, Integer> hours = new EnumMap<>(ClassType.class);
        if (lecture != null) {
            hours.put(ClassType.LECTURE, lecture);
        }
        if (practice != null) {
            hours.put(ClassType.PRACTICE, practice);
        }
        if (seminar != null) {
            hours.put(ClassType.SEMINAR, seminar);
        }
        return hours;
    }

    private static EnumMap<ClassType, Integer> classAbsences(Integer lecture, Integer practice, Integer seminar) {
        EnumMap<ClassType, Integer> absences = new EnumMap<>(ClassType.class);
        if (lecture != null) {
            absences.put(ClassType.LECTURE, lecture);
        }
        if (practice != null) {
            absences.put(ClassType.PRACTICE, practice);
        }
        if (seminar != null) {
            absences.put(ClassType.SEMINAR, seminar);
        }
        return absences;
    }

    private static Event createSpecialEvent(
            EventDao eventDao,
            Course course,
            Room room,
            LocalDate date,
            LocalTime startsAt,
            LocalTime endsAt,
            EventType type,
            String description,
            Integer capacity
    ) {
        return eventDao.create(new Event(
                null,
                course,
                null,
                room,
                date,
                startsAt,
                endsAt,
                EventCategory.SPECIAL,
                type,
                false,
                description,
                capacity
        ));
    }

    private static void createClassEvents(EventDao eventDao, Class cls, Set<LocalDate> holidays) {
        List<Event> events = new ArrayList<>();
        LocalDate date = cls.validFrom().with(TemporalAdjusters.nextOrSame(cls.dayOfWeek()));
        while (!date.isAfter(cls.validTo())) {
            if (!holidays.contains(date)) {
                events.add(new Event(
                        null,
                        cls.course(),
                        cls,
                        cls.room(),
                        date,
                        cls.startsAt(),
                        cls.endsAt(),
                        EventCategory.CLASS,
                        EventType.valueOf(cls.type().name()),
                        false,
                        cls.description(),
                        cls.capacity()
                ));
            }
            date = date.plusWeeks(1);
        }
        if (!events.isEmpty()) {
            eventDao.createAll(events);
        }
    }

    private static Set<LocalDate> holidayDates() {
        return Set.of(
                LocalDate.parse("2025-09-15"),
                LocalDate.parse("2025-11-01"),
                LocalDate.parse("2025-11-17")
        );
    }
}
