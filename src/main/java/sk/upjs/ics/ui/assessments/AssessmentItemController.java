package sk.upjs.ics.ui.assessments;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.eventregistration.RegistrationStatus;

import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.stream.Collectors;

public class AssessmentItemController {

    @FXML
    private VBox classesContainer;

    @FXML
    private Label instructorsLabel;

    @FXML
    private Button registrationButton;

    @FXML
    private Label statusDescLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label subtitleLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private Label typeLabel;

    @Setter
    private AssessmentActions actions;

    private AssessmentItemData data;

    @FXML
    void onRegistrationButtonAction(ActionEvent event) {
        if (actions == null || data == null) {
            return;
        }

        if (data.status() != null &&
                (data.status().equals(RegistrationStatus.REGISTERED) || data.status().equals(RegistrationStatus.WAITLISTED))) {
            Alert confirm = new Alert(
                    Alert.AlertType.CONFIRMATION,
                    "Do you want to remove yourself from the registration list for this term?",
                    ButtonType.YES, ButtonType.CANCEL
            );
            confirm.initOwner(registrationButton.getScene().getWindow());
            confirm.initModality(Modality.APPLICATION_MODAL);

            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    actions.cancelRegistration(data.event().id());
                }
            });
        } else {
            actions.registerOrWaitlist(data.event().id());
        }
    }

    public void setData(AssessmentItemData data) {
        this.data = data;
        titleLabel.setText(data.event().course().name());
        subtitleLabel.setText(
                data.event().course().code() + " • " +
                        data.event().date().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)) + " • " +
                        data.event().startsAt().format(DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                        data.event().endsAt().format(DateTimeFormatter.ofPattern("HH:mm")) +
                        (data.event().room() == null ? "" : " • " + data.event().room().code())
        );

        if (data.instructors() != null && !data.instructors().isEmpty()) {
            instructorsLabel.setText(
                    data.instructors().stream()
                            .map(u -> u.name() + " " + u.surname())
                            .collect(Collectors.joining(", "))
            );
        } else {
            instructorsLabel.setText("");
        }

        typeLabel.setText(data.event().type().name());
        typeLabel.getStyleClass().add(data.event().type().getChipStyleClass());

        if (data.status() != null && data.status().equals(RegistrationStatus.REGISTERED)) {
            statusLabel.setText("Registered");

            statusDescLabel.setText("Your spot is confirmed");

            registrationButton.setText("Signed up");
            registrationButton.getStyleClass().add("action-button--registered");
            return;
        }

        if (data.status() != null && data.status().equals(RegistrationStatus.WAITLISTED)) {
            statusLabel.setText("Waitlisted");

            statusDescLabel.setText("You will be registered automatically if a spot becomes available");

            registrationButton.setText("Waitlisted");
            registrationButton.getStyleClass().add("action-button--default");
            return;
        }

        if (data.event().capacity() == null || data.status() == null && data.registeredCount() < data.event().capacity()) {
            statusLabel.setText("Not registered");

            statusDescLabel.setText(
                    "Free spots are available: " +
                            ((data.event().capacity() == null) ? "∞" : data.event().capacity() - data.registeredCount() + " / " + data.event().capacity())
            );

            registrationButton.setText("Sign up");
            registrationButton.getStyleClass().add("action-button--default");
            return;
        }

        statusLabel.setText("Not registered");

        statusDescLabel.setText("Capacity is full, you may join the waitlist");

        registrationButton.setText("Waitlist");
        registrationButton.getStyleClass().add("action-button--default");
    }
}
