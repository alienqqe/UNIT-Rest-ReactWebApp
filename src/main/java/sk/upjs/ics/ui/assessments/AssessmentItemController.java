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

import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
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

    @FXML
    private ResourceBundle resources;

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
                    resources.getString("assessment.registration.cancel.confirm"),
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
        var locale = resources.getLocale();
        titleLabel.setText(data.event().course().name());
        String date = data.event().date().format(DateTimeFormatter.ofPattern("dd MMM yyyy", locale));
        String start = data.event().startsAt().format(DateTimeFormatter.ofPattern("HH:mm", locale));
        String end = data.event().endsAt().format(DateTimeFormatter.ofPattern("HH:mm", locale));
        if (data.event().room() == null) {
            subtitleLabel.setText(MessageFormat.format(resources.getString(
                    "assessment.item.subtitle"),
                    data.event().course().code(),
                    date,
                    start,
                    end
            ));
        } else {
            subtitleLabel.setText(MessageFormat.format(resources.getString(
                    "assessment.item.subtitle.withRoom"),
                    data.event().course().code(),
                    date,
                    start,
                    end,
                    data.event().room().code()
            ));
        }

        if (data.instructors() != null && !data.instructors().isEmpty()) {
            instructorsLabel.setText(
                    data.instructors().stream()
                            .map(u -> u.name() + " " + u.surname())
                            .collect(Collectors.joining(", "))
            );
        } else {
            instructorsLabel.setText("");
        }

        typeLabel.setText(resources.getString("assessment.type." + data.event().type().name()));
        typeLabel.getStyleClass().add(data.event().type().getChipStyleClass());

        if (data.status() != null && data.status().equals(RegistrationStatus.REGISTERED)) {
            statusLabel.setText(resources.getString("assessment.status.registered"));
            statusDescLabel.setText(resources.getString("assessment.status.registered.desc"));
            registrationButton.setText(resources.getString("assessment.button.signedUp"));
            registrationButton.getStyleClass().add("action-button--registered");
            return;
        }

        if (data.status() != null && data.status().equals(RegistrationStatus.WAITLISTED)) {
            statusLabel.setText(resources.getString("assessment.status.waitlisted"));
            statusDescLabel.setText(resources.getString("assessment.status.waitlisted.desc"));
            registrationButton.setText(resources.getString("assessment.button.waitlisted"));
            registrationButton.getStyleClass().add("action-button--default");
            return;
        }

        if (data.event().capacity() == null || data.status() == null && data.registeredCount() < data.event().capacity()) {
            statusLabel.setText(resources.getString("assessment.status.notRegistered"));
            String freeSpotsText = data.event().capacity() == null
                    ? resources.getString("assessment.spots.unlimited")
                    : MessageFormat.format(resources.getString(
                            "assessment.spots.remaining"),
                            data.event().capacity() - data.registeredCount(),
                            data.event().capacity()
                    );
            statusDescLabel.setText(MessageFormat.format(resources.getString("assessment.status.freeSpots"), freeSpotsText));
            registrationButton.setText(resources.getString("assessment.button.signUp"));
            registrationButton.getStyleClass().add("action-button--default");
            return;
        }

        statusLabel.setText(resources.getString("assessment.status.notRegistered"));
        statusDescLabel.setText(resources.getString("assessment.status.full"));
        registrationButton.setText(resources.getString("assessment.button.waitlist"));
        registrationButton.getStyleClass().add("action-button--default");
    }
}
