package sk.upjs.ics.ui.assessments;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import sk.upjs.ics.Factory;
import sk.upjs.ics.eventregistration.RegistrationStatus;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.ui.Refreshable;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class AssessmentController implements Refreshable {

    @FXML
    private VBox assessmentContainer;

    @FXML
    private CheckBox freeSpotsCheckBox;

    @FXML
    private Label registeredLabel;

    @FXML
    private CheckBox registeredCheckBox;

    @FXML
    private TextField searchTextField;

    @FXML
    private Label showingTermsLabel;

    @FXML
    private ResourceBundle resources;

    private final AssessmentService assessmentService = Factory.INSTANCE.getAssessmentService();
    private final EventService eventService = Factory.INSTANCE.getEventService();

    private final AssessmentActions actions = getActions(Auth.INSTANCE.getPrincipal().getId());

    private final List<AssessmentItemData> assessmentsCache = new ArrayList<>();

    @FXML
    void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadAssessments());
        freeSpotsCheckBox.selectedProperty().addListener((obs, o, n) -> loadAssessments());
        registeredCheckBox.selectedProperty().addListener((obs, o, n) -> loadAssessments());
    }

    @Override
    public void refresh() {
        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        assessmentsCache.clear();
        assessmentsCache.addAll(assessmentService.listAssessmentItemDataForStudent(currentUserId));
        loadAssessments();
    }

    private void loadAssessments() {
        List<AssessmentItemData> assessments = assessmentsCache;

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            assessments = assessments.stream()
                    .filter(a -> a.event().course() != null &&
                            (a.event().course().name().toLowerCase().contains(search.toLowerCase())
                                    || a.event().course().code().toLowerCase().contains(search.toLowerCase())))
                    .toList();
        }

        boolean registered = registeredCheckBox.isSelected();
        if (registered) {
            assessments = assessments.stream()
                    .filter(a -> a.status() != null && a.status().equals(RegistrationStatus.REGISTERED))
                    .toList();
        }

        boolean freeOnly = freeSpotsCheckBox.isSelected();
        if (freeOnly) {
            assessments = assessments.stream()
                    .filter(a -> a.event().capacity() == null || a.event().capacity() > a.registeredCount())
                    .toList();
        }

        showingTermsLabel.setText(MessageFormat.format(resources.getString("assessment.showing"), assessments.size()));

        long registeredCount = assessments.stream()
                .filter(a -> a.status() != null && a.status().equals(RegistrationStatus.REGISTERED))
                .count();
        registeredLabel.setText(MessageFormat.format(resources.getString("assessment.registered.count"), registeredCount));

        assessmentContainer.getChildren().clear();
        for (AssessmentItemData assessment : assessments) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./assessment-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AssessmentItemController controller = loader.getController();
            controller.setData(assessment);
            controller.setActions(actions);

            assessmentContainer.getChildren().add(root);
        }
    }

    private AssessmentActions getActions(long studentId) {
        return new AssessmentActions() {
            @Override
            public void registerOrWaitlist(long eventId) {
                eventService.registerStudentToSpecialEvent(eventId, studentId);
                refresh();
            }

            @Override
            public void cancelRegistration(long eventId) {
                eventService.cancelStudentRegistrationFromSpecialEvent(eventId, studentId);
                refresh();
            }
        };
    }
}
