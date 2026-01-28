package sk.upjs.ics.ui.timetable;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.List;

public record TimetableData(
        Integer weekNumber,
        EnumMap<DayOfWeek, List<TimetableItemData>> timetableItems,
        int collisionCount
) {
}
