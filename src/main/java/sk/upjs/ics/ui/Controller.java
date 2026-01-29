package sk.upjs.ics.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.security.Principal;
import sk.upjs.ics.ui.admin.classes.AdminClassController;
import sk.upjs.ics.ui.admin.courses.AdminCourseController;
import sk.upjs.ics.ui.dashboard.*;
import sk.upjs.ics.Factory;
import sk.upjs.ics.events.EventService;
import sk.upjs.ics.users.User;

import java.io.IOException;
import java.util.*;

public class Controller {

    @FXML
    private VBox adminButtonsContainer;

    @FXML
    private Button adminCoursesButton;

    @FXML
    private Button adminMajorsButton;

    @FXML
    private Button adminRoomsButton;

    @FXML
    private Button adminUsersButton;

    @FXML
    private Button assessmentsButton;

    @FXML
    private Label avatarLetterLabel;

    @FXML
    private Button backButton;

    @FXML
    private StackPane contentStackPane;

    @FXML
    private Button coursesButton;

    @FXML
    private Button dashboardButton;

    @FXML
    private BorderPane root;

    @FXML
    private Label screenDescriptionLabel;

    @FXML
    private Label screenTitleLabel;

    @FXML
    private VBox studentButtonsContainer;

    @FXML
    private Button timetableButton;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleLabel;

    private final Map<String, Screen> screenCache = new HashMap<>();
    private Button activeButton;
    private Parent activeRoot;

    private final MainNavActions myNav = getNavActions();

    @FXML
    private ResourceBundle resources;

    @FXML
    void onAssessmentsButtonAction(ActionEvent event) {
        screenTitleLabel.setText(I18N.get("screen.assessments.title"));
        screenDescriptionLabel.setText(I18N.get("screen.assessments.description"));
        showScreen("./assessments/assessment.fxml");
        setActiveButton(assessmentsButton);
    }

    @FXML
    void onBackButtonAction(ActionEvent event) {
        if (screenCache.containsKey("./admin/classes/admin-class.fxml")) {
            onAdminCoursesAction(null);
            screenCache.remove("./admin/classes/admin-class.fxml");
        }
        hideBackButton();
    }

    @FXML
    void onCoursesButtonAction(ActionEvent event) {
        screenTitleLabel.setText(I18N.get("screen.courses.title"));
        screenDescriptionLabel.setText(I18N.get("screen.courses.description"));
        showScreen("./courses/courses.fxml");
        setActiveButton(coursesButton);
    }

    @FXML
    void onDashboardButtonAction(ActionEvent event) {
        screenTitleLabel.setText(I18N.get("screen.dashboard.title"));
        screenDescriptionLabel.setText(I18N.get("screen.dashboard.description"));
        showScreen("./dashboard/dashboard.fxml");
        setActiveButton(dashboardButton);
    }

    @FXML
    void onSettingsButtonAction(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./settings.fxml"));
            loader.setResources(ResourceBundle.getBundle("sk.upjs.ics.i18n.messages", I18N.getLocale()));

            Parent root = loader.load();
            ThemeManager.registerRoot(root);

            Stage popupStage = new Stage();
            popupStage.setTitle("Settings");
            popupStage.initOwner(((Node) event.getSource()).getScene().getWindow());
            popupStage.initModality(Modality.APPLICATION_MODAL);
            popupStage.setScene(new Scene(root));

            SettingsController c = loader.getController();
            c.init(popupStage);
            c.setMainController(this);

            popupStage.show();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @FXML
    public void onTimetableButtonAction(ActionEvent event) {
        screenTitleLabel.setText(I18N.get("screen.timetable.title"));
        screenDescriptionLabel.setText(I18N.get("screen.timetable.description"));
        showScreen("./timetable/timetable.fxml");
        setActiveButton(timetableButton);
    }

    @FXML
    private void initialize() {
        Principal principal = Auth.INSTANCE.getPrincipal();

        ThemeManager.registerRoot(root);

        avatarLetterLabel.setText(principal.getName().substring(0, 1));
        userNameLabel.setText(principal.getName());
        userRoleLabel.setText(principal.getRole().name());

        switch (principal.getRole()) {
            case ADMIN -> {
                studentButtonsContainer.setVisible(false);
                studentButtonsContainer.setManaged(false);
                onAdminMajorsAction(null);
            }
            case INSTRUCTOR, STUDENT -> {
                adminButtonsContainer.setVisible(false);
                adminButtonsContainer.setManaged(false);
                onDashboardButtonAction(null);
            }
        }
    }

    private Screen showScreen(String fxmlPath) {
        if (activeRoot != null) {
            activeRoot.setVisible(false);
        }
        Screen screen = screenCache.get(fxmlPath);
        if (screen == null) {
            screen = loadScreen(fxmlPath);
            screenCache.put(fxmlPath, screen);
            contentStackPane.getChildren().add(screen.root());
        }

        screen.root().toFront();
        screen.root().setVisible(true);
        activeRoot = screen.root();
        if (screen.controller() instanceof Refreshable r) {
            r.refresh();
        }
        return screen;
    }

    private Screen loadScreen(String fxmlPath) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath), I18N.getBundle());
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new IllegalArgumentException("Failed to load: " + fxmlPath, e);
        }

        Object controller = loader.getController();
        if (controller instanceof DashboardController d) {
            d.setNav(myNav);
        }
        if (controller instanceof AdminCourseController c) {
            c.setNav(myNav);
        }
        return new Screen(root, controller);
    }

    private void setActiveButton(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-link-active");
        }
        button.getStyleClass().add("nav-link-active");
        activeButton = button;
    }

    public void refreshTexts() {
        dashboardButton.setText(I18N.get("dashboard"));
        timetableButton.setText(I18N.get("timetable"));
        coursesButton.setText(I18N.get("courses"));
        assessmentsButton.setText(I18N.get("assessments"));

        adminMajorsButton.setText(I18N.get("adminMajors"));
        adminUsersButton.setText(I18N.get("adminUsers"));
        adminCoursesButton.setText(I18N.get("adminCourses"));
        adminRoomsButton.setText(I18N.get("adminRooms"));

        avatarLetterLabel.setText(Auth.INSTANCE.getPrincipal().getName().substring(0, 1));
        userNameLabel.setText(Auth.INSTANCE.getPrincipal().getName());
        userRoleLabel.setText(I18N.get("role." + Auth.INSTANCE.getPrincipal().getRole().name()));

        screenCache.clear();
        contentStackPane.getChildren().clear();
        activeRoot = null;

        if (activeButton == timetableButton) onTimetableButtonAction(null);
        else if (activeButton == coursesButton) onCoursesButtonAction(null);
        else if (activeButton == adminMajorsButton) onAdminMajorsAction(null);
        else if (activeButton == adminUsersButton) onAdminUsersAction(null);
        else if (activeButton == adminCoursesButton) onAdminCoursesAction(null);
        else if (activeButton == adminRoomsButton) onAdminRoomsAction(null);
        else onDashboardButtonAction(null);
    }

    public void setLightTheme() {
        ThemeManager.setDarkTheme(false);
    }

    public void setDarkTheme() {
        ThemeManager.setDarkTheme(true);
    }

    @FXML
    public void onAdminMajorsAction(ActionEvent actionEvent) {
        screenTitleLabel.setText(I18N.get("screen.admin.majors.title"));
        screenDescriptionLabel.setText(I18N.get("screen.admin.majors.description"));
        showScreen("./admin/majors/major.fxml");
        setActiveButton(adminMajorsButton);
    }

    @FXML
    public void onAdminUsersAction(ActionEvent actionEvent) {
        screenTitleLabel.setText(I18N.get("screen.admin.users.title"));
        screenDescriptionLabel.setText(I18N.get("screen.admin.users.description"));
        showScreen("./admin/users/user.fxml");
        setActiveButton(adminUsersButton);
    }

    @FXML
    public void onAdminCoursesAction(ActionEvent actionEvent) {
        screenTitleLabel.setText(I18N.get("screen.admin.courses.title"));
        screenDescriptionLabel.setText(I18N.get("screen.admin.courses.description"));
        showScreen("./admin/courses/admin-course.fxml");
        setActiveButton(adminCoursesButton);
    }

    @FXML
    public void onAdminRoomsAction(ActionEvent actionEvent) {
        screenTitleLabel.setText(I18N.get("screen.admin.rooms.title"));
        screenDescriptionLabel.setText(I18N.get("screen.admin.rooms.description"));
        showScreen("./admin/rooms/room.fxml");
        setActiveButton(adminRoomsButton);
    }

    private void showBackButton() {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-link-active");
        }
        backButton.setVisible(true);
        backButton.setManaged(true);
    }

    private void hideBackButton() {
        backButton.setVisible(false);
        backButton.setManaged(false);
    }

    private MainNavActions getNavActions() {
        return new MainNavActions() {
            @Override
            public void showTimetable() {
                onTimetableButtonAction(null);
            }

            @Override
            public void showAdminClasses(Course course) {
                screenTitleLabel.setText(I18N.get("screen.admin.classes.title"));
                screenDescriptionLabel.setText(I18N.get("screen.admin.classes.description") + " " +
                        course.name() + " (" + course.code() + ")");
                Screen screen = showScreen("./admin/classes/admin-class.fxml");
                if (screen.controller() instanceof AdminClassController c) {
                    c.setNav(myNav);
                    c.setCourse(course);
                }
                showBackButton();
            }

            @Override
            public void showAdminInstructors(Course course) {

            }

            @Override
            public void showAdminSpecialEvents(Course course) {

            }

            @Override
            public void showEditUser(User user) {

            }

            @Override
            public void showCourses(User user) {

            }

            @Override
            public void showYearRegistration(User user) {

            }
        };
    }
}
