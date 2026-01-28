package sk.upjs.ics.ui.admin.classes;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.classes.Class;

import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class AdminClassItemController {

    @FXML
    private Label subtitleLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private Label typeLabel;

    @Setter
    private AdminClassCrudActions crud;
    @Setter
    private AdminClassNavActions nav;

    private Class cls;

    @FXML
    void onClassEventsButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showClassEvents(cls);
        }
    }

    @FXML
    void onDeleteButtonAction(ActionEvent event) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Do you want to delete class: " + cls.dayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " +
                        cls.startsAt().format(DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                        cls.endsAt().format(DateTimeFormatter.ofPattern("HH:mm")) + "?",
                ButtonType.YES, ButtonType.CANCEL
        );
        confirm.initOwner(titleLabel.getScene().getWindow());
        confirm.initModality(Modality.APPLICATION_MODAL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES && crud != null) {
                crud.deleteClass(cls);
            }
        });
    }

    @FXML
    void onEditButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showEditClass(cls);
        }
    }

    @FXML
    void onMembershipButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showMembership(cls);
        }
    }

    public void setData(Class cls) {
        this.cls = cls;
        titleLabel.setText(
                cls.dayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + ", " +
                        cls.startsAt().format(DateTimeFormatter.ofPattern("HH:mm")) + " - " +
                        cls.endsAt().format(DateTimeFormatter.ofPattern("HH:mm"))
        );

        subtitleLabel.setText(
                cls.room().code() + " • " +
                        cls.validFrom().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " - " +
                        cls.validTo().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")) + " • capacity: " +
                        cls.capacity()
        );

        typeLabel.setText(cls.type().toString());
        typeLabel.getStyleClass().add(cls.type().getChipStyleClass());
    }
}
