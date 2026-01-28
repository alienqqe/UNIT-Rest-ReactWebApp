package sk.upjs.ics.ui.admin.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.courses.Completion;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.CourseService;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.ui.MainNavActions;
import sk.upjs.ics.ui.Refreshable;

import java.io.IOException;
import java.util.List;

public class AdminCourseController implements Refreshable {
    @FXML
    private VBox courseContainer;

    @FXML
    private ComboBox<Completion> completionComboBox;

    @FXML
    private ComboBox<Semester> semesterComboBox;

    @FXML
    private TextField searchTextField;

    @FXML
    private Label showingCoursesLabel;

    private final CourseService courseService = Factory.INSTANCE.getCourseService();

    private List<Course> courseCache = null;

    private final AdminCourseCrudActions myCrud = getCrudActions();
    private final AdminCourseNavActions myNav = getNavActions();

    @Setter
    private MainNavActions nav;

    @FXML
    void onCreateButtonAction(ActionEvent event) {
        showManagement(null);
    }

    @FXML
    void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadCourses());

        completionComboBox.getItems().add(null);
        completionComboBox.getItems().addAll(Completion.values());
        completionComboBox.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> loadCourses());

        semesterComboBox.getItems().add(null);
        semesterComboBox.getItems().addAll(Semester.values());
        semesterComboBox.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> loadCourses());
    }

    @Override
    public void refresh() {
        courseCache = null;
        loadCourses();
    }

    private void loadCourses() {
        List<Course> courses = courseCache;
        if (courses == null) {
            courses = courseService.listAllCoursesOrderByName();
            courseCache = courses;
        }

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            courses = courses.stream()
                    .filter(c -> c.name().toLowerCase().contains(search.toLowerCase()) || c.code().toLowerCase().contains(search.toLowerCase()))
                    .toList();
        }

        Semester semester = semesterComboBox.getValue();
        if (semester != null) {
            courses = courses.stream()
                    .filter(c -> c.semester().equals(semester))
                    .toList();
        }

        Completion completion = completionComboBox.getValue();
        if (completion != null) {
            courses = courses.stream()
                    .filter(c -> c.completion().equals(completion))
                    .toList();
        }

        showingCoursesLabel.setText("Showing courses: " + courses.size());

        courseContainer.getChildren().clear();
        for (Course course : courses) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./admin-course-item.fxml"));
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AdminCourseItemController controller = loader.getController();
            controller.setData(course);
            controller.setCrud(myCrud);
            controller.setNav(myNav);

            courseContainer.getChildren().add(root);
        }
    }

    private void showManagement(Course course) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("./course-management.fxml"));
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Stage dialog = new Stage();
        dialog.setTitle("Create course");
        dialog.setScene(new Scene(root));

        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.initOwner(courseContainer.getScene().getWindow());

        CourseManagementController controller = loader.getController();
        controller.setCrud(myCrud);
        if (course != null) {
            dialog.setTitle("Edit course");
            controller.setEditMode(course);
        }

        dialog.showAndWait();
    }

    private AdminCourseCrudActions getCrudActions() {
        return new AdminCourseCrudActions() {
            @Override
            public void createCourse(Course course) {
                if (course != null) {
                    courseService.createCourse(course);
                    refresh();
                }
            }

            @Override
            public void updateCourse(Course course) {
                if (course != null) {
                    courseService.updateCourse(course);
                    refresh();
                }
            }

            @Override
            public void deleteCourse(Course course) {
                if (course != null) {
                    courseService.deleteCourse(course.id());
                    refresh();
                }
            }
        };
    }

    private AdminCourseNavActions getNavActions() {
        return new AdminCourseNavActions() {
            @Override
            public void showClasses(Course course) {
                nav.showAdminClasses(course);
            }

            @Override
            public void showInstructors(Course course) {
                nav.showAdminInstructors(course);
            }

            @Override
            public void showSpecialEvents(Course course) {
                nav.showAdminSpecialEvents(course);
            }

            @Override
            public void showEditCourse(Course course) {
                showManagement(course);
            }
        };
    }
}
