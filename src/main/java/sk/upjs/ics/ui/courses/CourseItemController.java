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
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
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

    @FXML
    private ResourceBundle resources;

    private Long courseId;
    private MyCourseItemActions myCourseItemActions;
    private AvailableCourseItemActions availableCourseItemActions;

    @FXML
    void onRegistrationButtonAction(ActionEvent event) {
        if (myCourseItemActions != null) {
            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    resources.getString("courses.course.unregister.confirm"),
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
        statisticsLabel.setText(MessageFormat.format(resources.getString(
                "courses.course.stats"),
                data.courseWithGrade().course().code(),
                data.courseWithGrade().course().credits()
        ));

        requirementLabel.setText(resources.getString("courses.requirement." + data.requirement().name()));
        semesterLabel.setText(resources.getString("courses.semester." + data.courseWithGrade().course().semester().name()));
        completionLabel.setText(resources.getString("courses.completion." + data.courseWithGrade().course().completion().name()));

        if (data.courseWithGrade().grade() != null) {
            viewTypeLabel.setText(resources.getString("courses.grade.label"));
            hoursLabel.setText(resources.getString("courses.grade.subtitle"));

            Grade grade = data.courseWithGrade().grade();
            String gradeDescription = null;
            String gradeStyle = null;
            switch (grade) {
                case A -> {
                    gradeDescription = resources.getString("courses.grade.desc.A");
                    gradeStyle = "chip--green";
                }
                case B -> {
                    gradeDescription = resources.getString("courses.grade.desc.B");
                    gradeStyle = "chip--teal";
                }
                case C -> {
                    gradeDescription = resources.getString("courses.grade.desc.C");
                    gradeStyle = "chip--blue";
                }
                case D -> {
                    gradeDescription = resources.getString("courses.grade.desc.D");
                    gradeStyle = "chip--purple";
                }
                case E -> {
                    gradeDescription = resources.getString("courses.grade.desc.E");
                    gradeStyle = "chip--yellow";
                }
                case FX, X -> {
                    gradeDescription = resources.getString("courses.grade.desc.FX");
                    gradeStyle = "chip--red";
                }
                case ABS -> {
                    gradeDescription = resources.getString("courses.grade.desc.ABS");
                }
            }
            gradeLabel.setText(grade.name());
            if (gradeStyle != null) {
                gradeLabel.getStyleClass().add(gradeStyle);
            }
            gradeDescriptionLabel.setText(gradeDescription);
            gradeContainer.setVisible(true);
            gradeContainer.setManaged(true);
            return;
        }
        if (data.canUnenroll()) {
            registrationButton.setVisible(true);
            registrationButton.setManaged(true);
            registrationButton.setText(resources.getString("courses.button.registered"));
            registrationButton.getStyleClass().remove("action-button--default");
            registrationButton.getStyleClass().add("action-button--registered");
            if (data.classItemsData() != null && !data.classItemsData().isEmpty()) {
                viewTypeLabel.setText(resources.getString("courses.classes.label"));
                Map<ClassType, Integer> hours = data.courseWithGrade().course().classHours();
                String hoursStr = resources.getString("courses.classes.choose");
                for (Map.Entry<ClassType, Integer> entry : hours.entrySet()) {
                    hoursStr += " " + entry.getValue() + " " +
                            resources.getString("courses.classType." + entry.getKey().name());
                }
                hoursLabel.setText(hoursStr);
                loadClasses(data.classItemsData());
            }
        }
    }

    private void loadClasses(List<ClassRegistrationItemData> classItemsData) {
        for (ClassRegistrationItemData data : classItemsData) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./class-registration-item.fxml"), resources);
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
        String statistics = MessageFormat.format(resources.getString("courses.course.stats"), data.course().code(), data.course().credits());

        String instructors = (data.instructors() == null || data.instructors().isEmpty())
                ? ""
                : data.instructors().stream()
                    .map(User::name)
                    .collect(Collectors.joining(", "));

        if (instructors.isEmpty()) {
            statisticsLabel.setText(statistics);
        } else {
            statisticsLabel.setText(MessageFormat.format(resources.getString("courses.course.stats.withInstructors"), data.course().code(), data.course().credits(), instructors));
        }

        requirementLabel.setText(resources.getString("courses.requirement." + data.requirement().name()));
        semesterLabel.setText(resources.getString("courses.semester." + data.course().semester().name()));
        completionLabel.setText(resources.getString("courses.completion." + data.course().completion().name()));

        viewTypeLabel.setText(resources.getString("courses.registration.label"));

        String years = data.recommendedYears().stream()
                .map(Object::toString)
                .collect(Collectors.joining(", "));
        hoursLabel.setText(MessageFormat.format(resources.getString("courses.recommendedYears"), years));

        registrationButton.getStyleClass().remove("action-button--registered");
        registrationButton.getStyleClass().add("action-button--default");
        registrationButton.setText(resources.getString("courses.button.signUp"));
        registrationButton.setVisible(true);
        registrationButton.setManaged(true);
    }
}
