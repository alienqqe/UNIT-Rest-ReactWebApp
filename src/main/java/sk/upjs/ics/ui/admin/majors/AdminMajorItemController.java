package sk.upjs.ics.ui.admin.majors;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.majors.Major;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public class AdminMajorItemController {
    @FXML
    private Label codeLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label yearLabel;

    @FXML
    private ResourceBundle resources;

    private Major major;

    @Setter
    private AdminMajorCrudActions crud;

    @Setter
    private AdminMajorNavActions nav;

    public void setData(Major major) {
        this.major = major;

        nameLabel.setText(major.name());
        codeLabel.setText(major.code());
        yearLabel.setText(MessageFormat.format(resources.getString("admin.majors.item.years"), major.yearsOfStudy()));
    }

    @FXML
    void onDeleteButtonAction(ActionEvent event) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                MessageFormat.format(resources.getString("admin.majors.delete.confirm"), major.name(), major.code()),
                ButtonType.YES, ButtonType.CANCEL
        );
        confirm.initOwner(nameLabel.getScene().getWindow());
        confirm.initModality(Modality.APPLICATION_MODAL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES && crud != null) {
                crud.delete(major);
            }
        });
    }

    @FXML
    void onEditButtonAction(ActionEvent event) {
        if (nav != null) {
            nav.showEditMajor(major);
        }
    }

}
