package sk.upjs.ics;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.jdbc.core.JdbcOperations;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password4j.BcryptPassword4jPasswordEncoder;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

// https://testcontainers.com/modules/postgresql/
public abstract class TestContainers {

    static final PostgreSQLContainer postgres;

    static {
        postgres = new PostgreSQLContainer(DockerImageName.parse("postgres"))
                .withDatabaseName("db")
                .withCopyFileToContainer(
                        MountableFile.forHostPath("./init.sql"), "/docker-entrypoint-initdb.d/init.sql"
                );
        postgres.start();
        System.setProperty("DB_JDBC", postgres.getJdbcUrl());
        System.setProperty("DB_USER", "unit_app");
        System.setProperty("DB_PASSWORD", "unit");
    }

    protected void clearTables() {
        var jdbc = Factory.INSTANCE.getJdbcOperations();
        jdbc.update("TRUNCATE TABLE majors_courses, classes_memberships, courses_instructors, event_registrations, " +
                "attendances, submissions, assignments, course_enrollments, year_enrollments, " +
                "special_events, events, classes, rooms, courses, majors, users " +
                "RESTART IDENTITY CASCADE");
    }

    @BeforeEach
    void setUpBase() {
        clearTables();

        var jdbc = Factory.INSTANCE.getJdbcOperations();

        // fill users
        var salt = BCrypt.gensalt();
        jdbc.update("INSERT INTO users (name, surname, email, password_hash, gender, birthdate, active, role) " +
                "VALUES ('John', 'Doe', 'john.doe@student.upjs.sk', '" + BCrypt.hashpw("johnpw", salt) + "', 'MALE', '2004-03-12', true, 'STUDENT')");
        jdbc.update("INSERT INTO users (name, surname, email, password_hash, gender, birthdate, active, role) " +
                "VALUES ('Zuzana', 'Novakova', 'zuzana.novakova@instructor.upjs.sk', '" + BCrypt.hashpw("zuzanapw", salt) + "', 'FEMALE', '2000-02-22', true, 'INSTRUCTOR')");
        jdbc.update("INSERT INTO users (name, surname, email, password_hash, gender, birthdate, active, role) " +
                "VALUES ('Filip', 'Michalik', 'filip.michalik@student.upjs.sk', '" + BCrypt.hashpw("filippw", salt) + "', 'MALE', '2000-02-01', true, 'INSTRUCTOR')");

        // fill courses
        jdbc.update("INSERT INTO courses (name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences) " +
                "VALUES ('Algorithms and Data Structures', 'ADS', 7, 'SUMMER', 'ASSESSMENT', 1, 1, null, null, null, null)");
        jdbc.update("INSERT INTO courses (name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences) " +
                "VALUES ('Math 101', 'MATH101', 5, 'WINTER', 'EXAM', 1, 2, null, null, 5, null)");
        jdbc.update("INSERT INTO courses (name, code, credits, semester, completion, lecture_hours, practice_hours, seminar_hours, lecture_absences, practice_absences, seminar_absences) " +
                "VALUES ('Databases', 'DB101', 5, 'WINTER', 'EXAM', 1, 2, null, null, 5, null)");


        // fill majors
        jdbc.update("INSERT INTO majors (name, code, years_of_study) " +
                "VALUES ('INFORMATICS', 'Ib', 3);");
        jdbc.update("INSERT INTO majors (name, code, years_of_study) " +
                "VALUES ('APPLIED INFORMATICS', 'AIb', 3);");



        // fill rooms
        jdbc.update("INSERT INTO rooms (code, location, capacity) " +
                "VALUES ('LAB-A1', '5 Oak Avenue, Ground floor', 60)");
        jdbc.update("INSERT INTO rooms (code, location, capacity) " +
                "VALUES ('STU-102', '12 Maple Street, 1st floor', 60)");

        // fill courses_instructors
        jdbc.update("INSERT INTO courses_instructors (course_id, instructor_id) " +
                "VALUES (1, 2)");

        // fill classes
        jdbc.update("INSERT INTO classes (course_id, room_id, type, day_of_week, starts_at, ends_at, valid_from, valid_to, description, capacity) " +
                "VALUES (1, 1, 'LECTURE', 'THURSDAY', '15:20', '16:50', '2025-09-15', '2025-12-19', null, null)");
        jdbc.update("INSERT INTO classes (course_id, room_id, type, day_of_week, starts_at, ends_at, valid_from, valid_to, description, capacity) " +
                "VALUES (1, 2, 'PRACTICE', 'MONDAY', '11:40', '13:55', '2025-09-15', '2025-12-19', null, null)");
        jdbc.update("INSERT INTO classes (course_id, room_id, type, day_of_week, starts_at, ends_at, valid_from, valid_to, description, capacity) " +
                "VALUES (1, 2, 'LECTURE', 'SATURDAY', '07:00', '08:30', '2025-09-15', '2025-12-19', 'Weekend class :(', null)");

        // fill classes_memberships
        jdbc.update("INSERT INTO classes_memberships (user_id, class_id) " +
                "VALUES (1, 1)");
        jdbc.update("INSERT INTO classes_memberships (user_id, class_id) " +
                "VALUES (1, 2)");

        // fill year_enrollments
        jdbc.update("INSERT INTO year_enrollments (academic_year, student_id, major_id, year_of_study) " +
                "VALUES (2025, 1, 1, 2)");

        // fill course_enrollments
        jdbc.update("INSERT INTO course_enrollments (year_enrollment_id, course_id, grade) " +
                "VALUES (1, 1, 'A')");

        // fill majors_courses
        jdbc.update("INSERT INTO majors_courses (major_id, course_id, year_of_study, requirement) " +
                "VALUES (1, 1, 2, 'COMPULSORY')");
        jdbc.update("INSERT INTO majors_courses(major_id, course_id, year_of_study, requirement) " +
                "VALUES (1, 2, 2, 'ELECTIVE')");
        jdbc.update("INSERT INTO majors_courses(major_id, course_id, year_of_study, requirement) " +
                        "VALUES (1, 2, 3, 'COMPULSORY')");



        // fill events
        jdbc.update("INSERT INTO events (class_id, date, canceled) " +
                "VALUES (1, '2025-12-08', false)");
        jdbc.update("INSERT INTO events (class_id, date, canceled) " +
                "VALUES (2, '2025-11-24', false)");
        jdbc.update("INSERT INTO events (class_id, date, canceled) " +
                "VALUES (null, '2025-12-12', false)");

        // fill special_events
        jdbc.update("INSERT INTO special_events (event_id, course_id, room_id, starts_at, ends_at, type, description, capacity) " +
                "VALUES (3, 1, 1, '9:00', '13:00', 'EXAM', null, null)");

        // fill attendances
        jdbc.update("INSERT INTO attendances (event_id, student_id) " +
                "VALUES (2, 1)");
        jdbc.update("INSERT INTO attendances (event_id, student_id) " +
                "VALUES (3, 1)");

        // fill event_registrations
        jdbc.update("INSERT INTO event_registrations (user_id, special_event_id, registered_at, status) " +
                "VALUES (2, 3, '2025-12-11 23:00:00', 'REGISTERED')");
        jdbc.update("INSERT INTO event_registrations (user_id, special_event_id, registered_at, status) " +
                "VALUES (1, 3, '2025-12-12 09:00:00', 'REGISTERED')");

        // fill assignments?
        // fill submissions?
    }
}
