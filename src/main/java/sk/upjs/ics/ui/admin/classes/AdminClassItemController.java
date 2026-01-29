package sk.upjs.ics.ui.admin.classes;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.classes.Class;

import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ResourceBundle;

public class AdminClassItemController {

    @FXML
    private Label subtitleLabel;

    @FXML
    private Label titleLabel;

    @FXML
    private Label typeLabel;

    @FXML
    private ResourceBundle resources;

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
        var locale = resources.getLocale();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale);
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                MessageFormat.format(
                        resources.getString("admin.classes.delete.confirm"),
                        cls.dayOfWeek().getDisplayName(TextStyle.FULL, locale),
                        cls.startsAt().format(timeFormatter),
                        cls.endsAt().format(timeFormatter)
                ),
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
        var locale = resources.getLocale();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale);
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy", locale);
        titleLabel.setText(
                MessageFormat.format(
                        resources.getString("admin.classes.item.title"),
                        cls.dayOfWeek().getDisplayName(TextStyle.FULL, locale),
                        cls.startsAt().format(timeFormatter),
                        cls.endsAt().format(timeFormatter)
                )
        );

        String capacityText = cls.capacity() == null
                ? resources.getString("admin.classes.capacity.unlimited")
                : String.valueOf(cls.capacity());
        subtitleLabel.setText(MessageFormat.format(
                resources.getString("admin.classes.item.subtitle"),
                cls.room().code(),
                cls.validFrom().format(dateFormatter),
                cls.validTo().format(dateFormatter),
                capacityText
        ));

        typeLabel.setText(resources.getString("courses.classType." + cls.type().name()));
        typeLabel.getStyleClass().add(cls.type().getChipStyleClass());
    }
}
