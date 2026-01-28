package sk.upjs.ics.ui.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courseenrollments.Grade;
import sk.upjs.ics.users.User;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CourseItemController {

    @FXML
    private VBox classesContainer;

    @FXML
    private Label completionLabel;

    @FXML
    private HBox gradeContainer;

    @FXML
    private Label gradeDescriptionLabel;

    @FXML
    private Label gradeLabel;

    @FXML
    private Label hoursLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label requirementLabel;

    @FXML
    private Label semesterLabel;

    @FXML
    private Button registrationButton;

    @FXML
    private Label statisticsLabel;

    @FXML
    private Label viewTypeLabel;

    private Long courseId;
    private MyCourseItemActions myCourseItemActions;
    private AvailableCourseItemActions availableCourseItemActions;

    @FXML
    void onRegistrationButtonAction(ActionEvent event) {
        if (myCourseItemActions != null) {
            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Do you want to unregister from this course?",
                    ButtonType.YES, ButtonType.CANCEL
            );
            confirm.initOwner(registrationButton.getScene().getWindow());
            confirm.initModality(Modality.APPLICATION_MODAL);

            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    myCourseItemActions.unenrollCourse(courseId);
                }
            });
        }
        if (availableCourseItemActions != null) {
            availableCourseItemActions.enrollCourse(courseId);
        }
    }

    public void setMyCourseData(MyCourseItemData data, MyCourseItemActions actions) {
        this.courseId = data.courseWithGrade().course().id();
        this.myCourseItemActions = actions;

        nameLabel.setText(data.courseWithGrade().course().name());
        statisticsLabel.setText(data.courseWithGrade().course().code() + " • " + data.courseWithGrade().course().credits() + " credits");

        requirementLabel.setText(data.requirement().toString());
        semesterLabel.setText(data.courseWithGrade().course().semester().toString());
        completionLabel.setText(data.courseWithGrade().course().completion().toString());

        if (data.courseWithGrade().grade() != null) {
            viewTypeLabel.setText("Grade:");
            hoursLabel.setText("Your final grade is");

            Grade grade = data.courseWithGrade().grade();
            String gradeDescription = null;
            String gradeStyle = null;
            switch (grade) {
                case A -> {
                    gradeDescription = "Excellent";
                    gradeStyle = "chip--green";
                }
                case B -> {
                    gradeDescription = "Very well";
                    gradeStyle = "chip--teal";
                }
                case C -> {
                    gradeDescription = "Well";
                    gradeStyle = "chip--blue";
                }
                case D -> {
                    gradeDescription = "Satisfying";
                    gradeStyle = "chip--purple";
                }
                case E -> {
                    gradeDescription = "Sufficiently";
                    gradeStyle = "chip--yellow";
                }
                case FX, X -> {
                    gradeDescription = "Insufficient";
                    gradeStyle = "chip--red";
                }
                case ABS -> {
                    gradeDescription = "Completed";
                }
            }
            gradeLabel.setText(grade.name());
            gradeLabel.getStyleClass().add(gradeStyle);
            gradeDescriptionLabel.setText(gradeDescription);
            gradeContainer.setVisible(true);
            gradeContainer.setManaged(true);
            return;
        }
        if (data.canUnenroll()) {
            registrationButton.setVisible(true);
            registrationButton.setManaged(true);
            registrationButton.setText("Registered");
            registrationButton.getStyleClass().remove("action-button--default");
            registrationButton.getStyleClass().add("action-button--registered");
            if (data.classItemsData() != null && !data.classItemsData().isEmpty()) {
                viewTypeLabel.setText("Classes:");
                Map<ClassType, Integer> hours = data.courseWithGrade().course().classHours();
                String hoursStr = "Choose";
                for (Map.Entry<ClassType, Integer> entry : hours.entrySet()) {
                    hoursStr += " " + entry.getValue() + " " + entry.getKey();
                }
                hoursLabel.setText(hoursStr);
                loadClasses(data.classItemsData());
            }
        }
    }

    private void loadClasses(List<ClassRegistrationItemData> classItemsData) {
        for (ClassRegistrationItemData data : classItemsData) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./class-registration-item.fxml"));
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new IllegalArgumentException("Couldn't load class-registration-item.fxml");
            }

            ClassRegistrationItemController controller = loader.getController();
            controller.setData(data, myCourseItemActions);

            classesContainer.getChildren().add(root);
        }
        classesContainer.setVisible(true);
        classesContainer.setManaged(true);
    }

    public void setAvailableCourseData(AvailableCourseItemData data, AvailableCourseItemActions actions) {
        this.courseId = data.course().id();
        this.availableCourseItemActions = actions;

        nameLabel.setText(data.course().name());
        String statistics = data.course().code() + " • " + data.course().credits() + " credits";

        String instructors = (data.instructors() == null || data.instructors().isEmpty())
                ? ""
                : " • " + data.instructors().stream()
                    .map(User::name)
                    .collect(Collectors.joining(", "));

        statisticsLabel.setText(statistics + instructors);

        requirementLabel.setText(data.requirement().toString());
        semesterLabel.setText(data.course().semester().toString());
        completionLabel.setText(data.course().completion().toString());

        viewTypeLabel.setText("Registration:");

        String years = data.recommendedYears().stream()
                .map(Object::toString)
                .collect(Collectors.joining(", "));
        hoursLabel.setText("Recommended years: " + years);

        registrationButton.getStyleClass().remove("action-button--registered");
        registrationButton.getStyleClass().add("action-button--default");
        registrationButton.setVisible(true);
        registrationButton.setManaged(true);
    }
}
