package sk.upjs.ics.ui.admin.classes;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import lombok.Getter;
import lombok.Setter;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.ui.FeedbackActions;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Getter
public class ClassModel {
    @Setter
    private Long id = null;
    @Setter
    private Course course;
    @Setter
    private Room room;

    private final ObjectProperty<ClassType> typeProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<DayOfWeek> dayOfWeekProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> validFromProperty = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDate> validToProperty = new SimpleObjectProperty<>();
    private final StringProperty startsAtProperty = new SimpleStringProperty();
    private final StringProperty endsAtProperty = new SimpleStringProperty();
    private final StringProperty descriptionProperty = new SimpleStringProperty();
    private final StringProperty capacityProperty = new SimpleStringProperty();

    private final FeedbackActions feedback;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public ClassModel(FeedbackActions feedback) {
        this.feedback = feedback;
    }

    public Class getCls() {
        if (course == null) {
            feedback.setErrorMessage("Course is required");
            return null;
        }

        ClassType type = typeProperty.getValue();
        if (type == null) {
            feedback.setErrorMessage("Class type is required");
            return null;
        }

        DayOfWeek dayOfWeek = dayOfWeekProperty.getValue();
        if (dayOfWeek == null) {
            feedback.setErrorMessage("Day of week is required");
            return null;
        }

        LocalDate validFrom = validFromProperty.getValue();
        if (validFrom == null) {
            feedback.setErrorMessage("Valid from is required");
            return null;
        }

        LocalDate validTo = validToProperty.getValue();
        if (validTo == null) {
            feedback.setErrorMessage("Valid to is required");
            return null;
        }

        if (validTo.isBefore(validFrom)) {
            feedback.setErrorMessage("Valid to must be after or equal to valid from");
            return null;
        }

        LocalTime startsAt = parseTime(startsAtProperty.getValue(), "Starts at");
        if (startsAt == null) {
            return null;
        }

        LocalTime endsAt = parseTime(endsAtProperty.getValue(), "Ends at");
        if (endsAt == null) {
            return null;
        }

        if (!endsAt.isAfter(startsAt)) {
            feedback.setErrorMessage("Ends at must be after starts at");
            return null;
        }

        String description = descriptionProperty.getValue();
        if (description != null) {
            description = description.trim();
            if (description.isEmpty()) {
                description = null;
            }
        }

        String capacityInput = capacityProperty.getValue();
        Integer capacity = parseCapacity(capacityInput);
        if (capacityInput != null && !capacityInput.isBlank() && capacity == null) {
            return null;
        }

        return new Class(
                id,
                course,
                room,
                type,
                dayOfWeek,
                startsAt,
                endsAt,
                validFrom,
                validTo,
                description,
                capacity
        );
    }

    public void setEditMode(Class cls) {
        if (cls == null) {
            return;
        }

        id = cls.id();
        course = cls.course();
        room = cls.room();
        typeProperty.setValue(cls.type());
        dayOfWeekProperty.setValue(cls.dayOfWeek());
        validFromProperty.setValue(cls.validFrom());
        validToProperty.setValue(cls.validTo());
        startsAtProperty.setValue(formatTime(cls.startsAt()));
        endsAtProperty.setValue(formatTime(cls.endsAt()));
        descriptionProperty.setValue(cls.description());
        capacityProperty.setValue(cls.capacity() == null ? null : String.valueOf(cls.capacity()));
    }

    private LocalTime parseTime(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            feedback.setErrorMessage(fieldName + " is required");
            return null;
        }

        try {
            return LocalTime.parse(value.trim(), timeFormatter);
        } catch (DateTimeParseException e) {
            feedback.setErrorMessage(fieldName + " must be in HH:mm format");
            return null;
        }
    }

    private Integer parseCapacity(String capacityValue) {
        if (capacityValue == null || capacityValue.isBlank()) {
            return null;
        }

        try {
            int capacity = Integer.parseInt(capacityValue.trim());
            if (capacity <= 0) {
                feedback.setErrorMessage("Capacity must be greater than 0");
                return null;
            }
            return capacity;
        } catch (NumberFormatException e) {
            feedback.setErrorMessage("Capacity must be an integer number");
            return null;
        }
    }

    private String formatTime(LocalTime time) {
        return time == null ? null : time.format(timeFormatter);
    }
}
