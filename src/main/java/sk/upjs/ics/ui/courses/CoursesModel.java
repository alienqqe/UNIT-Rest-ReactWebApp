package sk.upjs.ics.ui.courses;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.majorcourses.Requirement;
import sk.upjs.ics.yearenrollments.YearEnrollment;

public class CoursesModel {
    private final ObjectProperty<YearEnrollment> yearEnrollmentProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Requirement> requirementProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<Semester> semesterProperty = new SimpleObjectProperty<>();

    public ObjectProperty<YearEnrollment> yearEnrollmentProperty() {
        return yearEnrollmentProperty;
    }

    public ObjectProperty<Requirement> requirementProperty() {
        return requirementProperty;
    }

    public ObjectProperty<Semester> semesterProperty() {
        return semesterProperty;
    }

    public YearEnrollment getYearEnrollment() {
        return yearEnrollmentProperty.getValue();
    }

    public Requirement getRequirement() {
        return requirementProperty.getValue();
    }

    public Semester getSemester() {
        return semesterProperty.getValue();
    }

    public void setYearEnrollment(YearEnrollment yearEnrollment) {
        yearEnrollmentProperty.setValue(yearEnrollment);
    }
}
