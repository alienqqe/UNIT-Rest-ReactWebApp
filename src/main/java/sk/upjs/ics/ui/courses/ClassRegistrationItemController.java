package sk.upjs.ics.ui.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import sk.upjs.ics.users.User;

import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.ResourceBundle;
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

    @FXML
    private ResourceBundle resources;

    private boolean enrolled;
    private Long classId;
    private MyCourseItemActions actions;

    @FXML
    void onRegistrationButtonAction(ActionEvent event) {
        if (enrolled) {
            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    resources.getString("courses.class.unenroll.confirm"),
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

        Locale locale = resources.getLocale();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale);
        dateTimeLabel.setText(
                MessageFormat.format(resources.getString(
                        "courses.class.datetime"),
                        data.cls().dayOfWeek().getDisplayName(TextStyle.SHORT, locale),
                        data.cls().startsAt().format(timeFormatter),
                        data.cls().endsAt().format(timeFormatter)
                )
        );

        // TODO instructors full name
        String instructors = data.instructors() == null || data.instructors().isEmpty()
                ? ""
                : data.instructors().stream()
                .map(i -> i.name() + " " + i.surname())
                .collect(Collectors.joining(", "));
        instructorLabel.setText(instructors);

        String capacity = data.cls().capacity() == null
                ? resources.getString("courses.class.capacity.unlimited")
                : data.cls().capacity().toString();
        spotsLabel.setText(MessageFormat.format(resources.getString("courses.class.spots"), data.takenSpots(), capacity));

        String style = data.cls().type().getChipStyleClass();
        typeLabel.setText(resources.getString("courses.classType." + data.cls().type().name()));
        if (style != null) {
            typeLabel.getStyleClass().add(style);
        }

        enrolled = data.enrolled();
        if (enrolled) {
            registrationButton.setText(resources.getString("courses.button.enrolled"));
            registrationButton.getStyleClass().remove("action-button--default");
            registrationButton.getStyleClass().add("action-button--registered");
            return;
        }
        registrationButton.setText(resources.getString("courses.button.signUp"));
        if (data.cls().capacity() != null && data.takenSpots() >= data.cls().capacity()) {
            registrationButton.setDisable(true);
        }
    }
}
