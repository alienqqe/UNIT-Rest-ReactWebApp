package sk.upjs.ics.ui.timetable;

import lombok.With;
import sk.upjs.ics.events.Event;

@With
public record TimetableItemData(
        Event event,
        double layoutY,
        double prefHeight,
        boolean inCollision
) {
}
