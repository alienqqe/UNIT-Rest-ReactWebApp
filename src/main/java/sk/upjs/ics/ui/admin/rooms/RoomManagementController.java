package sk.upjs.ics.ui.admin.rooms;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import lombok.Setter;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.ResourceBundle;

public class RoomManagementController {

@FXML
    public Label titleLabel;

    @FXML
    public TextField codeLabel;

    @FXML
    public TextField locationLabel;

    @FXML
    public TextField capacityLabel;

    @FXML
    public Label errorMessageLabel;

    @FXML
    public Button managmenetButton;

    @FXML
    private ResourceBundle resources;

    private RoomModel model;

    @Setter
    private AdminRoomCrudActions actions;

    @FXML
    public void onCancelButtonAction(ActionEvent actionEvent) {
        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    public void onManagementButtonAction(ActionEvent actionEvent) {
        Room room = model.getRoom();
        if (room == null) {
            return;
        }

        if (model.getId() == null) {
            actions.create(room);
        }
        else {
            actions.update(room);
        }
        titleLabel.getScene().getWindow().hide();
    }

    public void setEditMode(Room room) {
        titleLabel.setText(resources.getString("admin.rooms.management.title.edit"));
        managmenetButton.setText(resources.getString("admin.rooms.management.button.update"));
        model.setEditMode(room);
    }

    private FeedbackActions getFeedbackActions() {
        return new FeedbackActions() {
            @Override
            public void setErrorMessage(String m) {
                errorMessageLabel.setText(m);
                errorMessageLabel.setVisible(true);
                errorMessageLabel.setManaged(true);
            }
        };
    }

    @FXML
    void initialize() {
        model = new RoomModel(getFeedbackActions(), resources);
        codeLabel.textProperty().bindBidirectional(model.getCodeProperty());
        locationLabel.textProperty().bindBidirectional(model.getLocationProperty());
        capacityLabel.textProperty().bindBidirectional(model.getCapacityProperty());
    }
}
