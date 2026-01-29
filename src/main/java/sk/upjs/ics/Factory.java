package sk.upjs.ics;

import org.postgresql.ds.PGSimpleDataSource;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.attendances.AttendanceDao;
import sk.upjs.ics.attendances.AttendanceService;
import sk.upjs.ics.attendances.AttendanceServiceImpl;
import sk.upjs.ics.attendances.PostgresAttendanceDao;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.calendar.CalendarServiceImpl;
import sk.upjs.ics.classes.ClassDao;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.classes.ClassServiceImpl;
import sk.upjs.ics.classes.PostgresClassDao;
import sk.upjs.ics.classesmemberships.ClassMembershipDao;
import sk.upjs.ics.classesmemberships.PostgresClassMembershipDao;
import sk.upjs.ics.courseenrollments.CourseEnrollmentDao;
import sk.upjs.ics.courseenrollments.PostgresCourseEnrollmentDao;
import sk.upjs.ics.courses.*;
import sk.upjs.ics.eventregistration.EventRegistrationDao;
import sk.upjs.ics.eventregistration.PostgresEventRegistrationDao;
import sk.upjs.ics.events.EventDao;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.events.EventServiceImpl;
import sk.upjs.ics.events.PostgresEventDao;
import sk.upjs.ics.mail.MailService;
import sk.upjs.ics.mail.MailServiceImpl;
import sk.upjs.ics.majorcourses.MajorCourseDao;
import sk.upjs.ics.majorcourses.PostgresMajorCourseDao;
import sk.upjs.ics.majors.*;
import sk.upjs.ics.rooms.PostgresRoomDao;
import sk.upjs.ics.rooms.RoomDao;
import sk.upjs.ics.rooms.RoomService;
import sk.upjs.ics.rooms.RoomServiceImpl;
import sk.upjs.ics.security.AuthServiceImpl;
import sk.upjs.ics.ui.assessments.AssessmentService;
import sk.upjs.ics.ui.assessments.AssessmentServiceImpl;
import sk.upjs.ics.security.AuthDao;
import sk.upjs.ics.security.AuthService;
import sk.upjs.ics.security.PostgresAuthDao;
import sk.upjs.ics.ui.courses.CoursesService;
import sk.upjs.ics.ui.courses.CoursesServiceImpl;
import sk.upjs.ics.ui.dashboard.DashboardService;
import sk.upjs.ics.ui.dashboard.DashboardServiceImpl;
import sk.upjs.ics.ui.timetable.TimetableService;
import sk.upjs.ics.ui.timetable.TimetableServiceImpl;
import sk.upjs.ics.users.PostgresUserDao;
import sk.upjs.ics.users.UserDao;
import sk.upjs.ics.users.*;
import sk.upjs.ics.yearenrollments.PostgresYearEnrollmentDao;
import sk.upjs.ics.yearenrollments.YearEnrollmentDao;
import sk.upjs.ics.yearenrollments.YearEnrollmentService;
import sk.upjs.ics.yearenrollments.YearEnrollmentServiceImpl;

public enum Factory {
    INSTANCE;

    private volatile JdbcOperations jdbcOperations;

    private volatile UserDao userDao;
    private volatile CourseDao courseDao;
    private volatile EventDao eventDao;
    private volatile ClassDao classDao;
    private volatile AttendanceDao attendanceDao;
    private volatile ClassMembershipDao classMembershipDao;
    private volatile RoomDao roomDao;
    private volatile MajorDao majorDao;
    private volatile MajorCourseDao majorCourseDao;
    private volatile YearEnrollmentDao yearEnrollmentDao;
    private volatile CourseEnrollmentDao courseEnrollmentDao;
    private volatile EventRegistrationDao eventRegistrationDao;
    private volatile AuthDao authDao;

    private volatile EventService eventService;
    private volatile ClassService classService;
    private volatile AttendanceService attendanceService;
    private volatile CalendarService calendarService;
    private volatile YearEnrollmentService yearEnrollmentService;
    private volatile MajorService majorService;
    private volatile UserService userService;
    private volatile CourseService courseService;
    private volatile RoomService roomService;

    private volatile DashboardService dashboardService;
    private volatile TimetableService timetableService;
    private volatile CoursesService coursesService;
    private volatile AssessmentService assessmentService;
    private volatile AuthService authService;
    private volatile MailService mailService;

    private final Object lock = new Object();

    public JdbcOperations getJdbcOperations() {
        if (jdbcOperations == null) {
            synchronized (lock) {
                if (jdbcOperations == null) {
                    PGSimpleDataSource dataSource = new PGSimpleDataSource();
                    dataSource.setUrl(System.getProperty("DB_JDBC", "jdbc:postgresql://localhost:5433/db"));
                    dataSource.setUser(System.getProperty("DB_USER", "unit_app"));
                    dataSource.setPassword(System.getProperty("DB_PASSWORD", "unit"));
                    jdbcOperations = new JdbcTemplate(dataSource);
                }
            }
        }
        return jdbcOperations;
    }

    public UserDao getUserDao() {
        if (userDao == null) {
            synchronized (lock) {
                if (userDao == null) {
                    userDao = new PostgresUserDao(getJdbcOperations());
                }
            }
        }
        return userDao;
    }

    public CourseDao getCourseDao() {
        if (courseDao == null) {
            synchronized (lock) {
                if (courseDao == null) {
                    courseDao = new PostgresCourseDao(getJdbcOperations());
                }
            }
        }
        return courseDao;
    }

    public EventDao getEventDao() {
        if (eventDao == null) {
            synchronized (lock) {
                if (eventDao == null) {
                    eventDao = new PostgresEventDao(getJdbcOperations());
                }
            }
        }
        return eventDao;
    }

    public ClassDao getClassDao() {
        if (classDao == null) {
            synchronized (lock) {
                if (classDao == null) {
                    classDao = new PostgresClassDao(getJdbcOperations());
                }
            }
        }
        return classDao;
    }

    public AttendanceDao getAttendanceDao() {
        if (attendanceDao == null) {
            synchronized (lock) {
                if (attendanceDao == null) {
                    attendanceDao = new PostgresAttendanceDao(getJdbcOperations());
                }
            }
        }
        return attendanceDao;
    }

    public ClassMembershipDao getClassMembershipDao() {
        if (classMembershipDao == null) {
            synchronized (lock) {
                if (classMembershipDao == null) {
                    classMembershipDao = new PostgresClassMembershipDao(getJdbcOperations());
                }
            }
        }
        return classMembershipDao;
    }

    public YearEnrollmentDao getYearEnrollmentDao() {
        if (yearEnrollmentDao == null) {
            synchronized (lock) {
                if (yearEnrollmentDao == null) {
                    yearEnrollmentDao = new PostgresYearEnrollmentDao(getJdbcOperations());
                }
            }
        }
        return yearEnrollmentDao;
    }

    public CourseEnrollmentDao getCourseEnrollmentDao() {
        if (courseEnrollmentDao == null) {
            synchronized (lock) {
                if (courseEnrollmentDao == null) {
                    courseEnrollmentDao = new PostgresCourseEnrollmentDao(getJdbcOperations());
                }
            }
        }
        return courseEnrollmentDao;
    }

    public EventRegistrationDao getEventRegistrationDao() {
        if (eventRegistrationDao == null) {
            synchronized (lock) {
                if (eventRegistrationDao == null) {
                    eventRegistrationDao = new PostgresEventRegistrationDao(getJdbcOperations());
                }
            }
        }
        return eventRegistrationDao;
    }

    public RoomDao getRoomDao() {
        if (roomDao == null) {
            synchronized (lock) {
                if (roomDao == null) {
                    roomDao = new PostgresRoomDao(getJdbcOperations());
                }
            }
        }
        return roomDao;
    }

    public MajorDao getMajorDao() {
        if (majorDao == null) {
            synchronized (lock) {
                if (majorDao == null) {
                    majorDao = new PostgresMajorDao(getJdbcOperations());
                }
            }
        }
        return majorDao;
    }


    public MajorCourseDao getMajorCourseDao() {
        if (majorCourseDao == null) {
            synchronized (lock) {
                if (majorCourseDao == null) {
                    majorCourseDao = new PostgresMajorCourseDao(getJdbcOperations());
                }
            }
        }
        return majorCourseDao;
    }

    public AuthDao getAuthDao() {
        if (authDao == null) {
            synchronized (lock) {
                if (authDao == null) {
                    authDao = new PostgresAuthDao(getJdbcOperations());
                }
            }
        }
        return authDao;
    }

    public EventService getEventService() {
        if (eventService == null) {
            synchronized (lock) {
                if (eventService == null) {
                    eventService = new EventServiceImpl();
                }
            }
        }
        return eventService;
    }

    public ClassService getClassService() {
        if (classService == null) {
            synchronized (lock) {
                if (classService == null) {
                    classService = new ClassServiceImpl();
                }
            }
        }
        return classService;
    }

    public AttendanceService getAttendanceService() {
        if (attendanceService == null) {
            synchronized (lock) {
                if (attendanceService == null) {
                    attendanceService = new AttendanceServiceImpl();
                }
            }
        }
        return attendanceService;
    }

    public CalendarService getCalendarService() {
        if (calendarService == null) {
            synchronized (lock) {
                if (calendarService == null) {
                    calendarService = new CalendarServiceImpl();
                }
            }
        }
        return calendarService;
    }

    public YearEnrollmentService getYearEnrollmentService() {
        if (yearEnrollmentService == null) {
            synchronized (lock) {
                if (yearEnrollmentService == null) {
                    yearEnrollmentService = new YearEnrollmentServiceImpl();
                }
            }
        }
        return yearEnrollmentService;
    }

    public MajorService getMajorService() {
        if (majorService == null) {
            synchronized (lock) {
                if (majorService == null) {
                    majorService = new MajorServiceImpl();
                }
            }
        }
        return majorService;
    }

    public UserService getUserService() {
        if (userService == null) {
            synchronized (lock) {
                if (userService == null) {
                    userService = new UserServiceImpl();
                }
            }
        }
        return userService;
    }

    public DashboardService getDashboardService() {
        if (dashboardService == null) {
            synchronized (lock) {
                if (dashboardService == null) {
                    dashboardService = new DashboardServiceImpl();
                }
            }
        }
        return dashboardService;
    }

    public TimetableService getTimetableService() {
        if (timetableService == null) {
            synchronized (lock) {
                if (timetableService == null) {
                    timetableService = new TimetableServiceImpl();
                }
            }
        }
        return timetableService;
    }

    public RoomService getRoomService() {
        if (roomService == null) {
            synchronized (lock) {
                if (roomService == null) {
                    roomService = new RoomServiceImpl();
                }
            }
        }
        return roomService;
    }

    public CourseService getCourseService() {
        if (courseService == null) {
            synchronized (lock) {
                if (courseService == null) {
                    courseService = new CourseServiceImpl();
                }
            }
        }
        return courseService;
    }

    public CoursesService getCoursesService() {
        if (coursesService == null) {
            synchronized (lock) {
                if (coursesService == null) {
                    coursesService = new CoursesServiceImpl();
                }
            }
        }
        return coursesService;
    }

    public AssessmentService getAssessmentService() {
        if (assessmentService == null) {
            synchronized (lock) {
                if (assessmentService == null) {
                    assessmentService = new AssessmentServiceImpl();
                }
            }
        }
        return assessmentService;
    }

    public AuthService getAuthService() {
        if (authService == null) {
            synchronized (lock) {
                if (authService == null) {
                    authService = new AuthServiceImpl();
                }
            }
        }
        return authService;
    }

    public MailService getMailService() {
        if (mailService == null) {
            synchronized (lock) {
                if (mailService == null) {
                    mailService = new MailServiceImpl();
                }
            }
        }
        return mailService;
    }
}
