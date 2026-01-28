package sk.upjs.ics.ui.timetable;

import javafx.scene.layout.Pane;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarService;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventService;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class TimetableServiceImpl implements TimetableService {
    private final EventService eventService = Factory.INSTANCE.getEventService();
    private final CalendarService calendarService = Factory.INSTANCE.getCalendarService();

    @Setter
    private int timetableStartMinute;

    @Override
    public TimetableData getTimetableDataForUserAndCurrentWeek(long userId) {
        return getTimetableDataForUserAndWeekContainsDate(userId, LocalDate.now());
    }

    @Override
    public TimetableData getTimetableDataForUserAndWeekContainsDate(long userId, LocalDate date) {
        Integer week = calendarService.getAcademicWeek(date);

        List<Event> events = eventService.listEventsForUserAndWeekContainsDate(userId, date);
        EnumMap<DayOfWeek, List<TimetableItemData>> timetableItems = getTimetableItems(events);
        return new TimetableData(week, timetableItems, 0);
    }

    private EnumMap<DayOfWeek, List<TimetableItemData>> getTimetableItems(List<Event> events) {
        EnumMap<DayOfWeek, List<TimetableItemData>> timetableItems = new EnumMap<>(DayOfWeek.class);

        Map<DayOfWeek, List<Event>> eventsByDay = events.stream()
                .collect(Collectors.groupingBy(e -> e.date().getDayOfWeek()));

        for (Map.Entry<DayOfWeek, List<Event>> entry : eventsByDay.entrySet()) {
            List<Event> dayEvents = entry.getValue();
            dayEvents.sort(Comparator.comparing(Event::startsAt));

            List<TimetableItemData> dayItems = new ArrayList<>();
            timetableItems.put(entry.getKey(), dayItems);

            TimetableItemData prev = null;
            for (Event curr : dayEvents) {
                boolean inCollision = prev != null && curr.startsAt().isBefore(prev.event().endsAt());
                if (inCollision) {
                    prev = prev.withInCollision(true);
                    // prev doesn't change in the dayItems?
                }

                // layoutY and prefHeight computes later when calling recomputeLayout
                TimetableItemData item = new TimetableItemData(curr, 0, 0, inCollision);
                dayItems.add(item);

                prev = item;
            }
        }
        return timetableItems;
    }

    public void computeLayout(EnumMap<DayOfWeek, List<TimetableItemData>> timetableItems, double pxPerMinute) {
        for (List<TimetableItemData> items : timetableItems.values()) {
            for (int i = 0; i < items.size(); i++) {
                TimetableItemData item = items.get(i);
                Event event = item.event();
                int eventStartMinute = event.startsAt().getHour() * 60 + event.startsAt().getMinute();
                int offsetMinutes = eventStartMinute - timetableStartMinute;
                double layoutY = offsetMinutes * pxPerMinute;

                double prefHeight = event.getDuration() * pxPerMinute;
                items.set(i, item.withLayoutY(layoutY).withPrefHeight(prefHeight));
            }
        }
    }
}
