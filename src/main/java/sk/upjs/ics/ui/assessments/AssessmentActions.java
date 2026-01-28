package sk.upjs.ics.ui.assessments;

public interface AssessmentActions {
    void registerOrWaitlist(long eventId);

    void cancelRegistration(long eventId);
}
