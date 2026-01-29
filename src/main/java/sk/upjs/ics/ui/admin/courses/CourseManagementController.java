package sk.upjs.ics.ui.admin.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import lombok.Setter;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.ResourceBundle;

public class CourseManagementController {
    @FXML
    private TextField codeLabel;

    @FXML
    private ComboBox<Completion> completionComboBox;

    @FXML
    private TextField creditsLabel;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private TextField lectureAbsencesLabel;

    @FXML
    private TextField lectureHoursLabel;

    @FXML
    private Button managmenetButton;

    @FXML
    private TextField nameLabel;

    @FXML
    private TextField practiceAbsencesLabel;

    @FXML
    private TextField practiceHoursLabel;

    @FXML
    private ComboBox<Semester> semesterComboBox;

    @FXML
    private TextField seminarAbsencesLabel;

    @FXML
    private TextField seminarHoursLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private ResourceBundle resources;

    @Setter
    private AdminCourseCrudActions crud;

    private CourseModel model;

    @FXML
    void initialize() {
        model = new CourseModel(getFeedbackActions(), resources);
        semesterComboBox.getItems().addAll(Semester.values());
        completionComboBox.getItems().addAll(Completion.values());
        semesterComboBox.setConverter(new javafx.util.StringConverter<Semester>() {
            @Override
            public String toString(Semester semester) {
                return semester == null ? "" : resources.getString("courses.semester." + semester.name());
            }

            @Override
            public Semester fromString(String string) {
                return null;
            }
        });
        semesterComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Semester item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.semester." + item.name()));
            }
        });
        semesterComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Semester item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.semester." + item.name()));
            }
        });
        completionComboBox.setConverter(new javafx.util.StringConverter<Completion>() {
            @Override
            public String toString(Completion completion) {
                return completion == null ? "" : resources.getString("courses.completion." + completion.name());
            }

            @Override
            public Completion fromString(String string) {
                return null;
            }
        });
        completionComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Completion item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.completion." + item.name()));
            }
        });
        completionComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Completion item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.completion." + item.name()));
            }
        });

        nameLabel.textProperty().bindBidirectional(model.getNameProperty());
        codeLabel.textProperty().bindBidirectional(model.getCodeProperty());
        creditsLabel.textProperty().bindBidirectional(model.getCreditsProperty());
        semesterComboBox.valueProperty().bindBidirectional(model.getSemesterProperty());
        completionComboBox.valueProperty().bindBidirectional(model.getCompletionProperty());
        lectureHoursLabel.textProperty().bindBidirectional(model.getLectureHoursProperty());
        practiceHoursLabel.textProperty().bindBidirectional(model.getPracticeHoursProperty());
        seminarHoursLabel.textProperty().bindBidirectional(model.getSeminarHoursProperty());
        lectureAbsencesLabel.textProperty().bindBidirectional(model.getLectureAbsencesProperty());
        practiceAbsencesLabel.textProperty().bindBidirectional(model.getPracticeAbsencesProperty());
        seminarAbsencesLabel.textProperty().bindBidirectional(model.getSeminarAbsencesProperty());
    }

    @FXML
    void onCancelButtonAction(ActionEvent event) {
        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    void onManagementButtonAction(ActionEvent event) {
        Course course = model.getCourse();
        if (course == null) {
            return;
        }

        if (model.getId() == null) {
            crud.createCourse(course);
        }
        else {
            crud.updateCourse(course);
        }
        titleLabel.getScene().getWindow().hide();
    }

    public void setEditMode(Course course) {
        titleLabel.setText(resources.getString("admin.courses.management.title.edit"));
        managmenetButton.setText(resources.getString("admin.courses.management.button.update"));
        model.setEditMode(course);
    }

    private FeedbackActions getFeedbackActions() {
        return new FeedbackActions() {
            @Override
            public void setErrorMessage(String m) {
                errorMessageLabel.setText(m);
                errorMessageLabel.setVisible(true);
                errorMessageLabel.setManaged(true);
            }
        };
    }
}
