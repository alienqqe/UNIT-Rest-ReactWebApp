package sk.upjs.ics.ui.admin.majors;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

import lombok.Getter;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.ui.FeedbackActions;

@Getter
public class MajorModel {
    private Long id = null;

    private final StringProperty nameProperty = new SimpleStringProperty();
    private final StringProperty codeProperty = new SimpleStringProperty();
    private final StringProperty yearsOfStudyProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;

    public MajorModel(FeedbackActions feedback) {
        this.feedback = feedback;
    }

    public Major getMajor() {
        String name = nameProperty.getValue();
        if (name == null || name.isEmpty()) {
            feedback.setErrorMessage("Name is required");
            return null;
        }
        if (name.length() > 100) {
            feedback.setErrorMessage("Name can’t be longer than 100 characters");
            return null;
        }

        String code = codeProperty.getValue();
        if (code == null || code.isEmpty()) {
            feedback.setErrorMessage("Code is required");
            return null;
        }
        if (code.length() > 32) {
            feedback.setErrorMessage("Code can’t be longer than 32 characters");
            return null;
        }
        String yearOfStudyStr = yearsOfStudyProperty.getValue();
        if (yearOfStudyStr == null || yearOfStudyStr.isEmpty()) {
            feedback.setErrorMessage("Year of study is required");
            return null;
        }

        short yearOfStudy;
        try {
            yearOfStudy = Short.parseShort(yearOfStudyStr);
        } catch (NumberFormatException e) {
            feedback.setErrorMessage("Year of study must be an integer number");
            return null;
        }

        if (yearOfStudy <= 0) {
            feedback.setErrorMessage("Year of study must be greater than 0");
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
