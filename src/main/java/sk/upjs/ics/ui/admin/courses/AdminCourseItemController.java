package sk.upjs.ics.ui.admin.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.courses.Course;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public class AdminCourseItemController {

    @FXML
    private Label completionLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label semesterLabel;

    @FXML
    private Label statisticsLabel;

    @FXML
    private ResourceBundle resources;

    private Course course;
    @Setter
    private AdminCourseCrudActions crud;
    @Setter
    private AdminCourseNavActions nav;

    @FXML
    void onClassesButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showClasses(course);
        }
    }

    @FXML
    void onDeleteButtonAction(ActionEvent event) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                MessageFormat.format(resources.getString("admin.courses.delete.confirm"), course.name(), course.code()),
                ButtonType.YES, ButtonType.CANCEL
        );
        confirm.initOwner(nameLabel.getScene().getWindow());
        confirm.initModality(Modality.APPLICATION_MODAL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES && crud != null) {
                crud.deleteCourse(course);
            }
        });
    }

    @FXML
    void onEditButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showEditCourse(course);
        }
    }

    @FXML
    void onInstructorsButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showInstructors(course);
        }
    }

    @FXML
    void onSpecialEventsButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showSpecialEvents(course);
        }
    }

    public void setData(Course course) {
        this.course = course;
        nameLabel.setText(course.name());
        statisticsLabel.setText(MessageFormat.format(resources.getString("admin.courses.item.stats"), course.code(), course.credits()));
        semesterLabel.setText(resources.getString("courses.semester." + course.semester().name()));
        completionLabel.setText(resources.getString("courses.completion." + course.completion().name()));
    }
}
