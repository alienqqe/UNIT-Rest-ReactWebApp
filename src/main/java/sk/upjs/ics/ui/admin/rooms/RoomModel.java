package sk.upjs.ics.ui.admin.rooms;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.ui.FeedbackActions;

@Getter
public class RoomModel {
    private Long id = null;

    private final StringProperty codeProperty = new SimpleStringProperty();
    private final StringProperty locationProperty = new SimpleStringProperty();
    private final StringProperty capacityProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;

    public RoomModel(FeedbackActions feedback) {
        this.feedback = feedback;
    }

    public Room getRoom() {
        String code = codeProperty.getValue();
        if (code == null || code.isEmpty()) {
            feedback.setErrorMessage("Code is required");
            return null;
        }
        if (code.length() > 32) {
            feedback.setErrorMessage("Code can’t be longer than 32 characters");
            return null;
        }

        String location = locationProperty.getValue();
        if (location == null || location.isEmpty()) {
            feedback.setErrorMessage("Location is required");
            return null;
        }
        if (location.length() > 100) {
            feedback.setErrorMessage("Location can’t be longer than 100 characters");
            return null;
        }

        String capacityStr = capacityProperty.getValue();
        int capacity;
        try {
            capacity = Integer.parseInt(capacityStr);
        } catch (NumberFormatException e) {
            feedback.setErrorMessage("Capacity must be an integer number");
            return null;
        }

        if (capacity <= 0) {
            feedback.setErrorMessage("Capacity must be greater than 0");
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
