package sk.upjs.ics.ui.timetable;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;

public interface TimetableService {
    TimetableData getTimetableDataForUserAndCurrentWeek(long userId);

    TimetableData getTimetableDataForUserAndWeekContainsDate(long userId, LocalDate date);

    void computeLayout(EnumMap<DayOfWeek, List<TimetableItemData>> timetableItems, double pxPerMinute);
}
