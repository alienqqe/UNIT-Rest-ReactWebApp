package sk.upjs.ics.ui.assessments;

import sk.upjs.ics.Factory;
import sk.upjs.ics.eventregistration.RegistrationStatus;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserService;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AssessmentServiceImpl implements AssessmentService {
    private final EventService eventService = Factory.INSTANCE.getEventService();
    private final UserService userService = Factory.INSTANCE.getUserService();

    @Override
    public List<AssessmentItemData> listAssessmentItemDataForStudent(long studentId) {
        List<Event> terms = eventService.listTermsForStudentOrderByDate(studentId);
        List<Long> termIds = terms.stream()
                .map(Event::id)
                .toList();

        Map<Long, List<User>> instructorsByTerm = userService.listInstructorsByEventIn(termIds);
        Map<Long, Integer> registeredCountByTerm = eventService.getRegisteredCountByEventIn(termIds);
        Map<Long, RegistrationStatus> statusByTerm = eventService.getRegistrationStatusByEventInForUser(termIds, studentId);

        List<AssessmentItemData> dataList = new ArrayList<>();
        for (Event term : terms) {
            List<User> instructors = instructorsByTerm.get(term.id());
            int registeredCount = registeredCountByTerm.getOrDefault(term.id(), 0);
            RegistrationStatus status = statusByTerm.get(term.id());

            AssessmentItemData data = new AssessmentItemData(term, instructors, registeredCount, status);
            dataList.add(data);
        }
        return dataList;
    }
}
