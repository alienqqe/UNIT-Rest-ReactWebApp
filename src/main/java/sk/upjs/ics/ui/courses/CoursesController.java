package sk.upjs.ics.ui.courses;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.courseenrollments.CourseWithGrade;
import sk.upjs.ics.courseenrollments.Grade;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.courses.Semester;
import sk.upjs.ics.majorcourses.Requirement;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.ui.Refreshable;
import sk.upjs.ics.yearenrollments.YearEnrollment;
import sk.upjs.ics.yearenrollments.YearEnrollmentService;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;

public class CoursesController implements Refreshable {

    @FXML
    private ComboBox<YearEnrollment> yearEnrollmentComboBox;

    @FXML
    private Button availableCoursesButton;

    @FXML
    private VBox coursesContainer;

    @FXML
    private Label coursesSubtitle;

    @FXML
    private Label coursesTitle;

    @FXML
    private Label creditsLabel;

    @FXML
    private Label enrolledCoursesLabel;

    @FXML
    private Button myCoursesButton;

    @FXML
    private ComboBox<Requirement> requirementComboBox;

    @FXML
    private ComboBox<Semester> semesterComboBox;

    @FXML
    private ResourceBundle resources;

    private Button activeButton;

    private final CoursesService coursesService = Factory.INSTANCE.getCoursesService();
    private final YearEnrollmentService yearEnrollmentService = Factory.INSTANCE.getYearEnrollmentService();
    private final ClassService classService = Factory.INSTANCE.getClassService();

    private final Map<Long, List<MyCourseItemData>> myCoursesCache = new HashMap<>();
    private List<AvailableCourseItemData> availableCoursesCache = null;
    private YearEnrollment currentYear = null;

    private final CoursesModel model = new CoursesModel();

    @FXML
    void onMyCoursesButtonAction(ActionEvent event) {
        coursesTitle.setText(resources.getString("courses.title.my"));
        coursesSubtitle.setText(resources.getString("courses.subtitle.my"));
        setActiveButton(myCoursesButton);
        refresh();
    }

    @FXML
    void onAvailableCoursesButtonAction(ActionEvent event) {
        coursesTitle.setText(resources.getString("courses.title.available"));
        coursesSubtitle.setText(resources.getString("courses.subtitle.available"));
        setActiveButton(availableCoursesButton);
        refresh();
    }

    private void setActiveButton(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("courses-tab--active");
        }
        button.getStyleClass().add("courses-tab--active");
        activeButton = button;
    }

    @FXML
    private void initialize() {
        yearEnrollmentComboBox.valueProperty().bindBidirectional(model.yearEnrollmentProperty());
        requirementComboBox.valueProperty().bindBidirectional(model.requirementProperty());
        semesterComboBox.valueProperty().bindBidirectional(model.semesterProperty());

        requirementComboBox.setConverter(new StringConverter<Requirement>() {
            @Override
            public String toString(Requirement requirement) {
                return requirement == null ? "" : resources.getString("courses.requirement." + requirement.name());
            }

            @Override
            public Requirement fromString(String string) {
                return null;
            }
        });
        requirementComboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Requirement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.requirement." + item.name()));
            }
        });
        requirementComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Requirement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.requirement." + item.name()));
            }
        });
        requirementComboBox.getItems().add(null);
        requirementComboBox.getItems().addAll(Requirement.values());
        model.requirementProperty().addListener((obs, o, n) -> loadCourses());

        semesterComboBox.setConverter(new StringConverter<Semester>() {
            @Override
            public String toString(Semester semester) {
                return semester == null ? "" : resources.getString("courses.semester." + semester.name());
            }

            @Override
            public Semester fromString(String string) {
                return null;
            }
        });
        semesterComboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Semester item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.semester." + item.name()));
            }
        });
        semesterComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Semester item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.semester." + item.name()));
            }
        });
        semesterComboBox.getItems().add(null);
        semesterComboBox.getItems().addAll(Semester.values());
        model.semesterProperty().addListener((obs, o, n) -> loadCourses());

        model.yearEnrollmentProperty().addListener((obs, o, n) -> loadCourses());

        onMyCoursesButtonAction(null);
    }

    private void invalidateCache() {
        myCoursesCache.clear();
        availableCoursesCache = null;
        currentYear = null;
    }

    @Override
    public void refresh() {
        invalidateCache();
        if (!coursesService.canEditEnrollment()) {
            availableCoursesButton.setDisable(true);
        }
        if (activeButton.equals(myCoursesButton)) {
            refreshMyCourses();
        }
        else {
            refreshAvailableCourses();
        }
    }

    public void loadCourses() {
        if (model.getYearEnrollment() != null && activeButton.equals(myCoursesButton)) {
            loadMyCourses(model.getYearEnrollment());
        }
        else if (activeButton.equals(availableCoursesButton)) {
            loadAvailableCourses(currentYear);
        }
    }

    public void refreshMyCourses() {
        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        List<YearEnrollment> yearEnrollments = coursesService.listYearEnrollmentsForStudent(currentUserId);
        if (yearEnrollments == null || yearEnrollments.isEmpty()) {
            return;
        }

        YearEnrollment selectedYear = model.getYearEnrollment();
        if (selectedYear == null) {
            selectedYear = yearEnrollments.getFirst();
        }

        yearEnrollmentComboBox.getItems().clear();
        yearEnrollmentComboBox.getItems().addAll(yearEnrollments);
        model.setYearEnrollment(selectedYear);
        yearEnrollmentComboBox.setDisable(false);

        loadMyCourses(selectedYear);
    }

    private void loadMyCourses(YearEnrollment selectedYear) {
        List<MyCourseItemData> myCourses = myCoursesCache.get(selectedYear.id());
        if (myCourses == null) {
            myCourses = coursesService.listMyCourseItemDataForYearEnrollment(selectedYear);
            myCoursesCache.put(selectedYear.id(), myCourses);
        }

        if (model.getRequirement() != null) {
            myCourses = myCourses.stream()
                    .filter(d -> d.requirement().equals(model.getRequirement()))
                    .toList();
        }
        if (model.getSemester() != null) {
            myCourses = myCourses.stream()
                    .filter(d -> d.courseWithGrade().course().semester().equals(model.getSemester()))
                    .toList();
        }

        int enrolledCoursesCount = myCourses.size();
        int totalCredits = myCourses.stream()
                .map(MyCourseItemData::courseWithGrade)
                .map(CourseWithGrade::course)
                .mapToInt(Course::credits)
                .sum();

        Set<Grade> completedGrades = Set.of(Grade.A, Grade.B, Grade.C, Grade.D, Grade.E, Grade.ABS);
        int completedCredits = myCourses.stream()
                .map(MyCourseItemData::courseWithGrade)
                .filter(cwg -> cwg.grade() != null && completedGrades.contains(cwg.grade()))
                .map(CourseWithGrade::course)
                .mapToInt(Course::credits)
                .sum();

        enrolledCoursesLabel.setText(MessageFormat.format(resources.getString("courses.summary.enrolled"), enrolledCoursesCount));
        creditsLabel.setText(MessageFormat.format(resources.getString("courses.summary.credits"), completedCredits, totalCredits));
        creditsLabel.setVisible(true);
        creditsLabel.setManaged(true);

        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        MyCourseItemActions actions = new MyCourseItemActions() {
            @Override
            public void unenrollCourse(long courseId) {
                yearEnrollmentService.unenrollCourseFromYearEnrollment(courseId, selectedYear.id());
                refresh();
            }

            @Override
            public void enrollClass(long classId) {
                classService.enrollUserToClass(currentUserId, classId);
                refresh();
            }

            @Override
            public void unenrollClass(long classId) {
                classService.unenrollUserFromClass(currentUserId, classId);
                refresh();
            }
        };

        coursesContainer.getChildren().clear();
        for (MyCourseItemData data : myCourses) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./course-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new IllegalArgumentException();
            }

            CourseItemController controller = loader.getController();
            controller.setMyCourseData(data, actions);

            coursesContainer.getChildren().add(root);
        }
    }

    public void refreshAvailableCourses() {
        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        YearEnrollment currentYear = coursesService.getCurrentYearEnrollmentForStudent(currentUserId);
        model.setYearEnrollment(currentYear);
        yearEnrollmentComboBox.setDisable(true);

        loadAvailableCourses(currentYear);
    }

    public void loadAvailableCourses(YearEnrollment currentYear) {
        this.currentYear = currentYear;

        List<AvailableCourseItemData> availableCourses = availableCoursesCache;
        if (availableCoursesCache == null) {
            availableCourses = coursesService.listAvailableCourseItemDataForStudent(currentYear);
            availableCoursesCache = availableCourses;
        }

        if (model.getRequirement() != null) {
            availableCourses = availableCourses.stream()
                    .filter(d -> d.requirement().equals(model.getRequirement()))
                    .toList();
        }
        if (model.getSemester() != null) {
            availableCourses = availableCourses.stream()
                    .filter(d -> d.course().semester().equals(model.getSemester()))
                    .toList();
        }

        int coursesCount = availableCourses.size();
        enrolledCoursesLabel.setText(MessageFormat.format(resources.getString("courses.summary.showing"), coursesCount));
        creditsLabel.setVisible(false);
        creditsLabel.setManaged(false);

        AvailableCourseItemActions actions = new AvailableCourseItemActions() {
            @Override
            public void enrollCourse(long courseId) {
                yearEnrollmentService.enrollCourseToYearEnrollment(courseId, currentYear.id());
                refresh();
            }
        };

        coursesContainer.getChildren().clear();
        for (AvailableCourseItemData data : availableCourses) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./course-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new IllegalArgumentException();
            }

            CourseItemController controller = loader.getController();
            controller.setAvailableCourseData(data, actions);

            coursesContainer.getChildren().add(root);
        }
    }
}
