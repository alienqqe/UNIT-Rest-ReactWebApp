package sk.upjs.ics.ui.admin.courses;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

@Getter
public class CourseModel {
    private Long id = null;

    private final StringProperty nameProperty = new SimpleStringProperty();
    private final StringProperty codeProperty = new SimpleStringProperty();
    private final StringProperty creditsProperty = new SimpleStringProperty();
    private final ObjectProperty<Semester> semesterProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Completion> completionProperty = new SimpleObjectProperty<>();
    private final StringProperty lectureHoursProperty = new SimpleStringProperty();
    private final StringProperty practiceHoursProperty = new SimpleStringProperty();
    private final StringProperty seminarHoursProperty = new SimpleStringProperty();
    private final StringProperty lectureAbsencesProperty = new SimpleStringProperty();
    private final StringProperty practiceAbsencesProperty = new SimpleStringProperty();
    private final StringProperty seminarAbsencesProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;
    private final ResourceBundle resources;

    public CourseModel(FeedbackActions feedback, ResourceBundle resources) {
        this.feedback = feedback;
        this.resources = resources;
    }

    public Course getCourse() {
        String name = nameProperty.getValue();
        if (name == null || name.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.name.required"));
            return null;
        }
        if (name.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.name.length"));
            return null;
        }

        String code = codeProperty.getValue();
        if (code == null || code.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.code.required"));
            return null;
        }
        if (code.length() > 32) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.code.length"));
            return null;
        }

        String creditsStr = creditsProperty.getValue();
        if (creditsStr == null || creditsStr.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.credits.required"));
            return null;
        }

        int credits;
        try {
            credits = Integer.parseInt(creditsStr);
        } catch (NumberFormatException e) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.credits.integer"));
            return null;
        }

        if (credits <= 0) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.credits.min"));
            return null;
        }

        Semester semester = semesterProperty.getValue();
        if (semester == null) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.semester.required"));
            return null;
        }

        Completion completion = completionProperty.getValue();
        if (completion == null) {
            feedback.setErrorMessage(resources.getString("admin.courses.error.completion.required"));
            return null;
        }

        ClassType[] classTypes = {ClassType.LECTURE, ClassType.PRACTICE, ClassType.SEMINAR};

        Map<ClassType, Integer> classHours = new HashMap<>();
        String[] classHourStrings = {
                lectureHoursProperty.getValue(),
                practiceHoursProperty.getValue(),
                seminarHoursProperty.getValue()
        };
        for (int i = 0; i < classTypes.length; i++) {
            ClassType type = classTypes[i];
            String classHourStr = classHourStrings[i];
            if (classHourStr != null && !classHourStr.isEmpty()) {
                int hours;
                try {
                    hours = Integer.parseInt(classHourStr);
                } catch (NumberFormatException e) {
                    feedback.setErrorMessage(resources.getString("admin.courses.error.hours.integer"));
                    return null;
                }

                if (hours <= 0) {
                    feedback.setErrorMessage(resources.getString("admin.courses.error.hours.min"));
                    return null;
                }
                classHours.put(type, hours);
            }
        }

        Map<ClassType, Integer> classAbsences = new HashMap<>();
        String[] classAbsencesStrings = {
                lectureAbsencesProperty.getValue(),
                practiceAbsencesProperty.getValue(),
                seminarAbsencesProperty.getValue()
        };
        for (int i = 0; i < classTypes.length; i++) {
            ClassType type = classTypes[i];
            String classAbsencesStr = classAbsencesStrings[i];
            if (classAbsencesStr == null || classAbsencesStr.isEmpty()) {
                continue;
            }
            int absences;
            try {
                absences = Integer.parseInt(classAbsencesStr);
            } catch (NumberFormatException e) {
                feedback.setErrorMessage(resources.getString("admin.courses.error.absences.integer"));
                return null;
            }

            if (absences < 0) {
                feedback.setErrorMessage(resources.getString("admin.courses.error.absences.min"));
                return null;
            }
            classAbsences.put(type, absences);
        }

        return new Course(id, name, code, credits, semester, completion, classHours, classAbsences);
    }

    public void setEditMode(Course course) {
        id = course.id();
        nameProperty.setValue(course.name());
        codeProperty.setValue(course.code());
        creditsProperty.setValue(String.valueOf(course.credits()));
        semesterProperty.setValue(course.semester());
        completionProperty.setValue(course.completion());

        Map<ClassType, StringProperty> hoursProperties = Map.of(
                ClassType.LECTURE, lectureHoursProperty,
                ClassType.PRACTICE, practiceHoursProperty,
                ClassType.SEMINAR, seminarHoursProperty
        );

        course.classHours().forEach((type, hours) -> {
            StringProperty property = hoursProperties.get(type);
            if (property != null && hours != null) {
                property.setValue(String.valueOf(hours));
            }
        });

        Map<ClassType, StringProperty> absencesProperties = Map.of(
                ClassType.LECTURE, lectureAbsencesProperty,
                ClassType.PRACTICE, practiceAbsencesProperty,
                ClassType.SEMINAR, seminarAbsencesProperty
        );

        course.classAbsences().forEach((type, absences) -> {
            StringProperty property = absencesProperties.get(type);
            if (property != null && absences != null) {
                property.setValue(String.valueOf(absences));
            }
        });
    }
}
