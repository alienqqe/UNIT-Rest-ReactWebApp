package sk.upjs.ics.ui.dashboard;

import sk.upjs.ics.events.Event;
import sk.upjs.ics.users.User;

public record DashboardClassRow(
        Event event,
        User instructor,
        int absences,
        boolean moreThanOneInstructor
) {
}
