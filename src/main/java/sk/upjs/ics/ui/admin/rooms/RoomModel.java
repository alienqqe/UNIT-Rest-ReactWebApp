package sk.upjs.ics.ui.admin.rooms;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.ResourceBundle;

@Getter
public class RoomModel {
    private Long id = null;

    private final StringProperty codeProperty = new SimpleStringProperty();
    private final StringProperty locationProperty = new SimpleStringProperty();
    private final StringProperty capacityProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;
    private final ResourceBundle resources;

    public RoomModel(FeedbackActions feedback, ResourceBundle resources) {
        this.feedback = feedback;
        this.resources = resources;
    }

    public Room getRoom() {
        String code = codeProperty.getValue();
        if (code == null || code.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.code.required"));
            return null;
        }
        if (code.length() > 32) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.code.length"));
            return null;
        }

        String location = locationProperty.getValue();
        if (location == null || location.isEmpty()) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.location.required"));
            return null;
        }
        if (location.length() > 100) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.location.length"));
            return null;
        }

        String capacityStr = capacityProperty.getValue();
        int capacity;
        try {
            capacity = Integer.parseInt(capacityStr);
        } catch (NumberFormatException e) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.capacity.integer"));
            return null;
        }

        if (capacity <= 0) {
            feedback.setErrorMessage(resources.getString("admin.rooms.error.capacity.min"));
            return null;
        }

        return new Room(id, code, location, capacity);
    }

    public void setEditMode(Room room) {
        id = room.id();
        codeProperty.setValue(room.code());
        locationProperty.setValue(room.location());
        capacityProperty.setValue(String.valueOf(room.capacity()));
    }
}
