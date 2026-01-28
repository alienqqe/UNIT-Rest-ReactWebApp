package sk.upjs.ics.courses;

import lombok.With;
import sk.upjs.ics.classes.ClassType;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@With
public record Course(
    Long id,
    String name,
    String code,
    int credits,
    Semester semester,
    Completion completion,
    Map<ClassType, Integer> classHours,
    Map<ClassType, Integer> classAbsences
) {
    public static Course fromResultSet(ResultSet rs) throws SQLException {
        return fromResultSet(rs, "");
    }

    public static Course fromResultSet(ResultSet rs, String aliasPrefix) throws SQLException {
        long id = rs.getLong(aliasPrefix + "id");
        if (rs.wasNull()) {
            return null;
        }

        String name = rs.getString(aliasPrefix + "name");
        String code = rs.getString(aliasPrefix + "code");
        int credits = rs.getInt(aliasPrefix + "credits");
        Semester semester = Semester.valueOf(rs.getString(aliasPrefix + "semester"));
        Completion completion = Completion.valueOf(rs.getString(aliasPrefix + "completion"));

        Map<ClassType, Integer> classHours = new HashMap<>();
        String lectureHours = rs.getString(aliasPrefix + "lecture_hours");
        if (lectureHours != null)
            classHours.put(ClassType.valueOf("LECTURE"), Integer.parseInt(lectureHours));
        String practiceHours = rs.getString(aliasPrefix + "practice_hours");
        if (practiceHours != null)
            classHours.put(ClassType.valueOf("PRACTICE"), Integer.parseInt(practiceHours));
        String seminarHours = rs.getString(aliasPrefix + "seminar_hours");
        if (seminarHours != null)
            classHours.put(ClassType.valueOf("SEMINAR"), Integer.parseInt(seminarHours));

        Map<ClassType, Integer> classAbsences = new HashMap<>();
        String lectureAbsences = rs.getString(aliasPrefix + "lecture_absences");
        if (lectureAbsences != null)
            classAbsences.put(ClassType.valueOf("LECTURE"), Integer.parseInt(lectureAbsences));
        String practiceAbsences = rs.getString(aliasPrefix + "practice_absences");
        if (practiceAbsences != null)
            classAbsences.put(ClassType.valueOf("PRACTICE"), Integer.parseInt(practiceAbsences));
        String seminarAbsences = rs.getString(aliasPrefix + "seminar_absences");
        if (seminarAbsences != null)
            classAbsences.put(ClassType.valueOf("SEMINAR"), Integer.parseInt(seminarAbsences));

        return new Course(id, name, code, credits, semester, completion, classHours, classAbsences);
    }
}
