package sk.upjs.ics.ui.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import sk.upjs.ics.users.User;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.stream.Collectors;

public class ClassRegistrationItemController {

    @FXML
    private Label dateTimeLabel;

    @FXML
    private Label instructorLabel;

    @FXML
    private Button registrationButton;

    @FXML
    private Label spotsLabel;

    @FXML
    private Label typeLabel;

    private boolean enrolled;
    private Long classId;
    private MyCourseItemActions actions;

    @FXML
    void onRegistrationButtonAction(ActionEvent event) {
        if (enrolled) {
            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Do you want to unenroll from this class?",
                    ButtonType.YES, ButtonType.CANCEL
            );
            confirm.initOwner(registrationButton.getScene().getWindow());
            confirm.initModality(Modality.APPLICATION_MODAL);

            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    actions.unenrollClass(classId);
                }
            });
        } else {
            actions.enrollClass(classId);
        }
    }

    public void setData(ClassRegistrationItemData data, MyCourseItemActions actions) {
        this.classId = data.cls().id();
        this.actions = actions;

        dateTimeLabel.setText(
                data.cls().dayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " +
                        data.cls().startsAt().format(DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                        data.cls().endsAt().format(DateTimeFormatter.ofPattern("HH:mm"))
        );

        // TODO instructors full name
        String instructors = data.instructors() == null || data.instructors().isEmpty()
                ? ""
                : data.instructors().stream()
                .map(i -> i.name() + " " + i.surname())
                .collect(Collectors.joining(", "));
        instructorLabel.setText(instructors);

        String capacity = data.cls().capacity() == null ? "∞" : data.cls().capacity().toString();
        spotsLabel.setText(data.takenSpots() + " / " + capacity + " spots");

        String style = null;
        switch (data.cls().type()) {
            case LECTURE -> style = "chip--blue";
            case PRACTICE -> style = "chip--green";
            case SEMINAR -> style = "chip--purple";
        }
        typeLabel.setText(data.cls().type().name());
        typeLabel.getStyleClass().add(style);

        enrolled = data.enrolled();
        if (enrolled) {
            registrationButton.setText("Enrolled");
            registrationButton.getStyleClass().remove("action-button--default");
            registrationButton.getStyleClass().add("action-button--registered");
            return;
        }
        if (data.cls().capacity() != null && data.takenSpots() >= data.cls().capacity()) {
            registrationButton.setDisable(true);
        }
    }
}
