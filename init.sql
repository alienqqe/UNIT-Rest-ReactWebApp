CREATE SCHEMA IF NOT EXISTS unit;

CREATE TYPE unit.gender_type AS ENUM ('UNKNOWN', 'MALE', 'FEMALE');
CREATE TYPE unit.role_type AS ENUM ('STUDENT', 'INSTRUCTOR', 'ADMIN');
CREATE TYPE unit.semester_type AS ENUM ('WINTER', 'SUMMER');
CREATE TYPE unit.completion_type AS ENUM ('EXAM', 'CONTINUOUS_WITH_EXAM', 'ASSESSMENT', 'COMPLETION');
CREATE TYPE unit.class_type AS ENUM ('LECTURE', 'PRACTICE', 'SEMINAR');
CREATE TYPE unit.day_of_week_type AS ENUM ('MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY');
CREATE TYPE unit.special_event_type AS ENUM ('TEST', 'EXAM', 'CONSULTATION');
CREATE TYPE unit.registration_status_type AS ENUM ('REGISTERED', 'WAITLISTED');
CREATE TYPE unit.grade_type AS ENUM ('A', 'B', 'C', 'D', 'E', 'FX', 'X', 'ABS');
CREATE TYPE unit.submission_status_type AS ENUM ('SUBMITTED', 'GRADED');
CREATE TYPE unit.course_requirement_type AS ENUM ('COMPULSORY', 'COMPULSORY_ELECTIVE', 'ELECTIVE');

CREATE TABLE IF NOT EXISTS unit.users
(
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(100)     NOT NULL,
    surname       VARCHAR(100)     NOT NULL,
    email         VARCHAR(100)     NOT NULL,
    password_hash VARCHAR(100),
    gender        unit.gender_type NOT NULL DEFAULT 'UNKNOWN',
    birthdate     DATE CHECK (birthdate <= CURRENT_DATE),
    active        BOOLEAN          NOT NULL DEFAULT TRUE,
    role          unit.role_type   NOT NULL,
    CONSTRAINT users_email_unique UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS unit.courses
(
    id                BIGSERIAL PRIMARY KEY,
    name              VARCHAR(100)         NOT NULL,
    code              VARCHAR(32)          NOT NULL,
    credits           INT                  NOT NULL CHECK (credits > 0),
    semester          unit.semester_type   NOT NULL,
    completion        unit.completion_type NOT NULL,
    lecture_hours     INT CHECK (lecture_hours IS NULL OR lecture_hours > 0),
    practice_hours    INT CHECK (practice_hours IS NULL OR practice_hours > 0),
    seminar_hours     INT CHECK (seminar_hours IS NULL OR seminar_hours > 0),
    lecture_absences  INT CHECK (lecture_absences IS NULL OR lecture_absences >= 0),
    practice_absences INT CHECK (practice_absences IS NULL OR practice_absences >= 0),
    seminar_absences  INT CHECK (seminar_absences IS NULL OR seminar_absences >= 0),
    CONSTRAINT courses_code_unique UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS unit.rooms
(
    id       BIGSERIAL PRIMARY KEY,
    code     VARCHAR(32)  NOT NULL,
    location VARCHAR(100) NOT NULL,
    capacity INT,
    CONSTRAINT rooms_code_unique UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS unit.classes
(
    id          BIGSERIAL PRIMARY KEY,
    course_id   BIGINT                NOT NULL,
    room_id     BIGINT,
    type        unit.class_type       NOT NULL,
    day_of_week unit.day_of_week_type NOT NULL,
    starts_at   TIME                  NOT NULL,
    ends_at     TIME                  NOT NULL,
    valid_from  DATE                  NOT NULL,
    valid_to    DATE                  NOT NULL,
    description TEXT,
    capacity    INT,
    CHECK (ends_at > starts_at),
    CHECK (valid_to >= valid_from),
    CHECK (capacity IS NULL OR capacity > 0),
    CONSTRAINT fk_classes_courses1
        FOREIGN KEY (course_id)
            REFERENCES unit.courses (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_classes_classroom1
        FOREIGN KEY (room_id)
            REFERENCES unit.rooms (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.courses_instructors
(
    course_id     BIGINT NOT NULL,
    instructor_id BIGINT NOT NULL,
    PRIMARY KEY (course_id, instructor_id),
    CONSTRAINT fk_users_has_courses_users1
        FOREIGN KEY (instructor_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_users_has_courses_courses1
        FOREIGN KEY (course_id)
            REFERENCES unit.courses (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.classes_memberships
(
    user_id  BIGINT NOT NULL,
    class_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, class_id),
    CONSTRAINT fk_users_has_classes_users1
        FOREIGN KEY (user_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_users_has_classes_classes1
        FOREIGN KEY (class_id)
            REFERENCES unit.classes (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.events
(
    id       BIGSERIAL PRIMARY KEY,
    class_id BIGINT,
    date     DATE    NOT NULL,
    canceled BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_events_classes1
        FOREIGN KEY (class_id)
            REFERENCES unit.classes (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.special_events
(
    event_id    BIGINT                  NOT NULL,
    course_id   BIGINT                  NOT NULL,
    room_id     BIGINT,
    starts_at   TIME                    NOT NULL,
    ends_at     TIME                    NOT NULL,
    type        unit.special_event_type NOT NULL,
    description TEXT,
    capacity    INT,
    PRIMARY KEY (event_id),
    CHECK (ends_at > starts_at),
    CHECK (capacity IS NULL OR capacity > 0),
    CONSTRAINT fk_events_courses1
        FOREIGN KEY (course_id)
            REFERENCES unit.courses (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_special_events1
        FOREIGN KEY (event_id)
            REFERENCES unit.events (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_special_rooms1
        FOREIGN KEY (room_id)
            REFERENCES unit.rooms (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.event_registrations
(
    user_id          BIGINT                        NOT NULL,
    special_event_id BIGINT                        NOT NULL,
    registered_at    TIMESTAMPTZ                   NOT NULL,
    status           unit.registration_status_type NOT NULL,
    PRIMARY KEY (user_id, special_event_id),
    CONSTRAINT fk_users_has_special_events_users1
        FOREIGN KEY (user_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_events_registrations_special1
        FOREIGN KEY (special_event_id)
            REFERENCES unit.special_events (event_id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.majors
(
    id             BIGSERIAL PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    code           VARCHAR(32)  NOT NULL,
    years_of_study SMALLINT     NOT NULL,
    CONSTRAINT majors_code_unique UNIQUE (code)
);

CREATE TABLE IF NOT EXISTS unit.year_enrollments
(
    id            BIGSERIAL PRIMARY KEY,
    academic_year SMALLINT NOT NULL,
    student_id    BIGINT   NOT NULL,
    major_id      BIGINT   NOT NULL,
    year_of_study SMALLINT NOT NULL,
    CONSTRAINT academic_year_student_id_unique UNIQUE (academic_year, student_id),
    CONSTRAINT fk_enrollments_users1
        FOREIGN KEY (student_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_enrollments_major1
        FOREIGN KEY (major_id)
            REFERENCES unit.majors (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.course_enrollments
(
    year_enrollment_id BIGINT NOT NULL,
    course_id          BIGINT NOT NULL,
    grade              unit.grade_type,
    PRIMARY KEY (year_enrollment_id, course_id),
    CONSTRAINT fk_enrollments_has_courses_courses1
        FOREIGN KEY (course_id)
            REFERENCES unit.courses (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_course_enrollments_year_enrollments1
        FOREIGN KEY (year_enrollment_id)
            REFERENCES unit.year_enrollments (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.assignments
(
    id             BIGSERIAL PRIMARY KEY,
    course_id      BIGINT      NOT NULL,
    class_id       BIGINT,
    title          VARCHAR(45) NOT NULL,
    description    TEXT,
    date_time_from TIMESTAMPTZ NOT NULL,
    date_time_due  TIMESTAMPTZ,
    max_points     DECIMAL(5, 2),
    CONSTRAINT fk_assignments_classes1
        FOREIGN KEY (class_id)
            REFERENCES unit.classes (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_assignments_courses1
        FOREIGN KEY (course_id)
            REFERENCES unit.courses (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.submissions
(
    assignment_id BIGINT                      NOT NULL,
    student_id    BIGINT                      NOT NULL,
    answer        TEXT                        NOT NULL,
    uploaded_at   TIMESTAMPTZ                 NOT NULL,
    status        unit.submission_status_type NOT NULL,
    points        DECIMAL(5, 2),
    PRIMARY KEY (assignment_id, student_id),
    CONSTRAINT fk_users_has_homeworks_users1
        FOREIGN KEY (student_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_users_has_homeworks_homeworks1
        FOREIGN KEY (assignment_id)
            REFERENCES unit.assignments (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.attendances
(
    event_id   BIGINT NOT NULL,
    student_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, student_id),
    CONSTRAINT fk_events_has_users_events1
        FOREIGN KEY (event_id)
            REFERENCES unit.events (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION,
    CONSTRAINT fk_events_has_users_users1
        FOREIGN KEY (student_id)
            REFERENCES unit.users (id)
            ON DELETE NO ACTION
            ON UPDATE NO ACTION
);

CREATE TABLE IF NOT EXISTS unit.majors_courses
(
    major_id      BIGINT                       NOT NULL,
    course_id     BIGINT                       NOT NULL,
    year_of_study SMALLINT,
    requirement   unit.course_requirement_type NOT NULL,
    PRIMARY KEY (major_id, course_id, year_of_study),
    CONSTRAINT fk_majors_courses_major
        FOREIGN KEY (major_id) REFERENCES unit.majors (id),
    CONSTRAINT fk_majors_courses_course
        FOREIGN KEY (course_id) REFERENCES unit.courses (id)
);

CREATE INDEX IF NOT EXISTS idx_classes_course_id
    ON unit.classes (course_id);

CREATE INDEX IF NOT EXISTS idx_classes_room_id
    ON unit.classes (room_id);

CREATE INDEX IF NOT EXISTS idx_courses_instructors_instructor_id
    ON unit.courses_instructors (instructor_id);

CREATE INDEX IF NOT EXISTS idx_classes_memberships_class_id
    ON unit.classes_memberships (class_id);

CREATE INDEX IF NOT EXISTS idx_events_class_id
    ON unit.events (class_id);

CREATE INDEX IF NOT EXISTS idx_special_events_course_id
    ON unit.special_events (course_id);

CREATE INDEX IF NOT EXISTS idx_special_events_room_id
    ON unit.special_events (room_id);

CREATE INDEX IF NOT EXISTS idx_event_registrations_special_event_id
    ON unit.event_registrations (special_event_id);

CREATE INDEX IF NOT EXISTS idx_year_enrollments_student_id
    ON unit.year_enrollments (student_id);

CREATE INDEX IF NOT EXISTS idx_year_enrollments_major_id
    ON unit.year_enrollments (major_id);

CREATE INDEX IF NOT EXISTS idx_course_enrollments_course_id
    ON unit.course_enrollments (course_id);

CREATE INDEX IF NOT EXISTS idx_assignments_course_id
    ON unit.assignments (course_id);

CREATE INDEX IF NOT EXISTS idx_assignments_class_id
    ON unit.assignments (class_id);

CREATE INDEX IF NOT EXISTS idx_submissions_student_id
    ON unit.submissions (student_id);

CREATE INDEX IF NOT EXISTS idx_attendances_student_id
    ON unit.attendances (student_id);

CREATE ROLE unit_app
    LOGIN
    PASSWORD 'unit';

GRANT USAGE ON SCHEMA unit TO unit_app;

GRANT SELECT, INSERT, UPDATE, DELETE
    ON ALL TABLES IN SCHEMA unit
    TO unit_app;

GRANT USAGE, SELECT, UPDATE
    ON ALL SEQUENCES IN SCHEMA unit
    TO unit_app;

ALTER USER unit_app WITH SUPERUSER;

ALTER ROLE unit_app
    SET TIMEZONE TO 'Europe/Bratislava';

ALTER ROLE unit_app SET search_path TO unit, public;