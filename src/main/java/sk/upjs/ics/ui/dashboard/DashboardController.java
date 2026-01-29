package sk.upjs.ics.ui.dashboard;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.events.Event;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.ui.Controller;
import sk.upjs.ics.ui.MainNavActions;
import sk.upjs.ics.ui.Refreshable;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class DashboardController implements Refreshable {

    @FXML
    private VBox dashboardClassesContainer;

    @FXML
    private Label dashboardClassesStatisticsLabel;

    @FXML
    private Label dashboardDayStatisticsLabel;

    @FXML
    private VBox dashboardEventsContainer;

    @FXML
    private Label dashboardUserWelcomeLabel;

    @FXML
    private Label dashboardWeekSemesterLabel;

    private final DashboardService dashboardService = Factory.INSTANCE.getDashboardService();

    @Setter
    private MainNavActions nav;

    @FXML
    private java.util.ResourceBundle resources;


    @FXML
    void onViewTimetableAction(ActionEvent event) {
        if (nav != null) {
            nav.showTimetable();
        }
    }

    private void loadClasses(List<DashboardClassRow> todayClasses) {
        dashboardClassesContainer.getChildren().clear();

        for (DashboardClassRow row : todayClasses) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./dashboard-class-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new IllegalArgumentException();
            }

            DashboardClassItemController controller = loader.getController();
            controller.setData(row);

            dashboardClassesContainer.getChildren().add(root);
        }
    }

    private void loadEvents(List<Event> upcomingEvents) {
        dashboardEventsContainer.getChildren().clear();

        for (Event event : upcomingEvents) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./dashboard-event-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new IllegalArgumentException();
            }

            DashboardEventItemController controller = loader.getController();
            controller.setData(event);

            dashboardEventsContainer.getChildren().add(root);
        }
    }

    @Override
    public void refresh() {
        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        DashboardData dashboardData = dashboardService.getDashboardForUser(currentUserId);

        String name = Auth.INSTANCE.getPrincipal().getName();
        int classesCount = dashboardData.todayClasses().size();
        int eventsCount = dashboardData.upcomingEvents().size();

        dashboardUserWelcomeLabel.setText(java.text.MessageFormat.format(resources.getString("dashboard.greeting.title"), name));
        dashboardDayStatisticsLabel.setText(java.text.MessageFormat.format(resources.getString("dashboard.greeting.subtitle"), classesCount, eventsCount));
        dashboardWeekSemesterLabel.setText(java.text.MessageFormat.format(resources.getString("dashboard.weekSemester"), dashboardData.week(), dashboardData.semester()));

        var locale = resources.getLocale();
        String dateText = dashboardData.date().format(DateTimeFormatter.ofPattern("dd MMM uuuu", locale));
        dashboardClassesStatisticsLabel.setText(
                java.text.MessageFormat.format(resources.getString("dashboard.today.meta"), dashboardData.dayOfWeek(), dateText, classesCount));
        loadClasses(dashboardData.todayClasses());
        loadEvents(dashboardData.upcomingEvents());
    }
}
