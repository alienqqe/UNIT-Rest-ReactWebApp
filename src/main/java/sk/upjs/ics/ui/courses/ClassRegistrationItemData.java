package sk.upjs.ics.ui.courses;

import sk.upjs.ics.classes.Class;
import sk.upjs.ics.users.User;

import java.util.List;

public record ClassRegistrationItemData(
        Class cls,
        List<User> instructors,
        int takenSpots,
        boolean enrolled
) {
}
