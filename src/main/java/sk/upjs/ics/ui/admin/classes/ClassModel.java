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
import java.util.ResourceBundle;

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
    private final ResourceBundle resources;
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

    public ClassModel(FeedbackActions feedback, ResourceBundle resources) {
        this.feedback = feedback;
        this.resources = resources;
    }

    public Class getCls() {
        if (course == null) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.course.required"));
            return null;
        }

        ClassType type = typeProperty.getValue();
        if (type == null) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.type.required"));
            return null;
        }

        DayOfWeek dayOfWeek = dayOfWeekProperty.getValue();
        if (dayOfWeek == null) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.day.required"));
            return null;
        }

        LocalDate validFrom = validFromProperty.getValue();
        if (validFrom == null) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.validFrom.required"));
            return null;
        }

        LocalDate validTo = validToProperty.getValue();
        if (validTo == null) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.validTo.required"));
            return null;
        }

        if (validTo.isBefore(validFrom)) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.validTo.range"));
            return null;
        }

        LocalTime startsAt = parseTime(startsAtProperty.getValue(), "admin.classes.error.startsAt");
        if (startsAt == null) {
            return null;
        }

        LocalTime endsAt = parseTime(endsAtProperty.getValue(), "admin.classes.error.endsAt");
        if (endsAt == null) {
            return null;
        }

        if (!endsAt.isAfter(startsAt)) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.time.range"));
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

    private LocalTime parseTime(String value, String fieldKeyPrefix) {
        if (value == null || value.isBlank()) {
            feedback.setErrorMessage(resources.getString(fieldKeyPrefix + ".required"));
            return null;
        }

        try {
            return LocalTime.parse(value.trim(), timeFormatter);
        } catch (DateTimeParseException e) {
            feedback.setErrorMessage(resources.getString(fieldKeyPrefix + ".format"));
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
                feedback.setErrorMessage(resources.getString("admin.classes.error.capacity.min"));
                return null;
            }
            return capacity;
        } catch (NumberFormatException e) {
            feedback.setErrorMessage(resources.getString("admin.classes.error.capacity.integer"));
            return null;
        }
    }

    private String formatTime(LocalTime time) {
        return time == null ? null : time.format(timeFormatter);
    }
}
