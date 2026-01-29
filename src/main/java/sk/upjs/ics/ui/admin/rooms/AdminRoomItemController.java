package sk.upjs.ics.ui.admin.rooms;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.rooms.Room;

import java.text.MessageFormat;
import java.util.ResourceBundle;

public class AdminRoomItemController {
    @FXML
    public Label codeLabel;

    @FXML
    public Label detailsLabel;

    @FXML
    private ResourceBundle resources;

    private Room room;

    @Setter
    private AdminRoomCrudActions crud;

    @Setter
    private AdminRoomNavActions nav;


    public void setData(Room room) {
        this.room = room;

        codeLabel.setText(room.code());
        detailsLabel.setText(MessageFormat.format(resources.getString("admin.rooms.item.details"), room.location(), room.capacity()));
    }

    @FXML
    public void onEditButtonAction(ActionEvent actionEvent) {
        if (nav != null) {
            nav.showEditRoom(room);
        }
    }

    @FXML
    public void onDeleteButtonAction(ActionEvent actionEvent) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                MessageFormat.format(resources.getString("admin.rooms.delete.confirm"), room.code(), room.location()),
                ButtonType.YES, ButtonType.CANCEL
        );
        confirm.initOwner(codeLabel.getScene().getWindow());
        confirm.initModality(Modality.APPLICATION_MODAL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES && crud != null) {
                crud.delete(room);
            }
        });
    }
}
