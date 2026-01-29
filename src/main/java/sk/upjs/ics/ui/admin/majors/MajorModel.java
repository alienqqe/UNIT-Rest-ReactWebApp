package sk.upjs.ics.ui.admin.majors;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import lombok.Getter;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.ResourceBundle;

@Getter
public class MajorModel {
    private Long id = null;

    private final StringProperty nameProperty = new SimpleStringProperty();
    private final StringProperty codeProperty = new SimpleStringProperty();
    private final StringProperty yearsOfStudyProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;
    private final ResourceBundle resources;

    public MajorModel(FeedbackActions feedback, ResourceBundle resources) {
        this.feedback = feedback;
        this.resources = resources;
    }

    public Major getMajor() {
        String name = nameProperty.getValue();
        if (name == null || name.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.name.required"));
            return null;
        }
        if (name.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.name.length"));
            return null;
        }

        String code = codeProperty.getValue();
        if (code == null || code.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.code.required"));
            return null;
        }
        if (code.length() > 32) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.code.length"));
            return null;
        }
        String yearOfStudyStr = yearsOfStudyProperty.getValue();
        if (yearOfStudyStr == null || yearOfStudyStr.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.years.required"));
            return null;
        }

        short yearOfStudy;
        try {
            yearOfStudy = Short.parseShort(yearOfStudyStr);
        } catch (NumberFormatException e) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.years.integer"));
            return null;
        }

        if (yearOfStudy <= 0) {
            feedback.setErrorMessage(resources.getString("admin.majors.error.years.min"));
            return null;
        }

        return new Major(id, name, code, yearOfStudy);
    }

    public void setEditMode(Major major) {
        id = major.id();
        nameProperty.setValue(major.name());
        codeProperty.setValue(major.code());
        yearsOfStudyProperty.setValue(String.valueOf(major.yearsOfStudy()));
    }
}
