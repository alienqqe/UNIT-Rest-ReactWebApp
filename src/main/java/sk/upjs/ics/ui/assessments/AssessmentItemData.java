package sk.upjs.ics.ui.assessments;

import sk.upjs.ics.eventregistration.RegistrationStatus;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.users.User;

import java.util.List;

public record AssessmentItemData(
        Event event,
        List<User> instructors,
        int registeredCount,
        RegistrationStatus status
) {
}
