package sk.upjs.ics.ui.admin.classes;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassService;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.ui.MainNavActions;
import sk.upjs.ics.ui.ThemeManager;

import java.io.IOException;
import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;
import javafx.util.StringConverter;

public class AdminClassController {

    @FXML
    private CheckBox activeCheckBox;

    @FXML
    private VBox classContainer;

    @FXML
    private ComboBox<DayOfWeek> dayOfWeekComboBox;

    @FXML
    private TextField searchTextField;

    @FXML
    private Label showingClassesLabel;

    @FXML
    private ComboBox<ClassType> typeComboBox;

    @FXML
    private ResourceBundle resources;

    private final ClassService classService = Factory.INSTANCE.getClassService();

    @Setter
    private MainNavActions nav;

    private final AdminClassCrudActions myCrud = getCrudActions();
    private final AdminClassNavActions myNav = getNavActions();

    private List<Class> classCache; // ?

    private Course course;

    @FXML
    void onCreateButtonAction(ActionEvent event) {
        showManagement(null);
    }

    @FXML
    void initialize() {
        searchTextField.textProperty().addListener((obs, o, n) -> loadClasses());

        activeCheckBox.selectedProperty().addListener((obs, o, n) -> loadClasses());

        typeComboBox.setConverter(new StringConverter<ClassType>() {
            @Override
            public String toString(ClassType type) {
                return type == null ? "" : resources.getString("courses.classType." + type.name());
            }

            @Override
            public ClassType fromString(String string) {
                return null;
            }
        });
        typeComboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(ClassType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.classType." + item.name()));
            }
        });
        typeComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(ClassType item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("courses.classType." + item.name()));
            }
        });
        typeComboBox.getItems().add(null);
        typeComboBox.getItems().addAll(ClassType.values());
        typeComboBox.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> loadClasses());

        dayOfWeekComboBox.setConverter(new StringConverter<DayOfWeek>() {
            @Override
            public String toString(DayOfWeek day) {
                return day == null ? "" : resources.getString("admin.classes.day." + day.name());
            }

            @Override
            public DayOfWeek fromString(String string) {
                return null;
            }
        });
        dayOfWeekComboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(DayOfWeek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("admin.classes.day." + item.name()));
            }
        });
        dayOfWeekComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(DayOfWeek item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("admin.classes.day." + item.name()));
            }
        });
        dayOfWeekComboBox.getItems().add(null);
        dayOfWeekComboBox.getItems().addAll(DayOfWeek.values());
        dayOfWeekComboBox.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> loadClasses());
    }

    public void setCourse(Course course) {
        this.course = course;
        loadClasses();
    }

    private void loadClasses() {
        List<Class> classes = classCache;
        if (classes == null) {
            classes = classService.listClassesForCourseOrderByDate(course.id());
            classCache = classes;
        }

        String search = searchTextField.textProperty().getValue();
        if (search != null) {
            classes = classes.stream()
                    .filter(c -> c.room().code().toLowerCase().contains(search.toLowerCase()) ||
                            c.description() != null && c.description().toLowerCase().contains(search.toLowerCase()))
                    .toList();
        }

        boolean active = activeCheckBox.selectedProperty().getValue();
        if (active) {
            classes = classes.stream()
                    .filter(c -> !c.validFrom().isAfter(LocalDate.now())
                            && !c.validTo().isBefore(LocalDate.now()))
                    .toList();
        }

        ClassType type = typeComboBox.getValue();
        if (type != null) {
            classes = classes.stream()
                    .filter(c -> c.type().equals(type))
                    .toList();
        }

        DayOfWeek day = dayOfWeekComboBox.getValue();
        if (day != null) {
            classes = classes.stream()
                    .filter(c -> c.dayOfWeek().equals(day))
                    .toList();
        }

        showingClassesLabel.setText(MessageFormat.format(resources.getString("admin.classes.showing"), classes.size()));

        classContainer.getChildren().clear();
        for (Class cls : classes) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./admin-class-item.fxml"), resources);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            AdminClassItemController controller = loader.getController();
            controller.setData(cls);
            controller.setCrud(myCrud);
            controller.setNav(myNav);

            classContainer.getChildren().add(root);
        }
    }

    private void showManagement(Class cls) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("./class-management.fxml"), resources);
        Parent root;
        try {
            root = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        ThemeManager.registerRoot(root);

        Stage dialog = new Stage();
        dialog.setTitle(resources.getString("admin.classes.management.dialog.create"));
        dialog.setScene(new Scene(root));

        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(classContainer.getScene().getWindow());

        ClassManagementController controller = loader.getController();
        controller.setCrud(myCrud);
        controller.setCourse(course);
        if (cls != null) {
            dialog.setTitle(resources.getString("admin.classes.management.dialog.edit"));
            controller.setEditMode(cls);
        }

        dialog.showAndWait();
    }

    private AdminClassCrudActions getCrudActions() {
        return new AdminClassCrudActions() {
            @Override
            public void createClass(Class cls) {
                if (cls != null) {
                    classService.createClass(cls);
                }
            }

            @Override
            public void updateClass(Class cls) {
                if (cls != null) {
                    classService.updateClass(cls);
                }
            }

            @Override
            public void deleteClass(Class cls) {
                if (cls != null) {
                    classService.deleteClass(cls.id());
                }
            }
        };
    }

    private AdminClassNavActions getNavActions() {
        return new AdminClassNavActions() {
            @Override
            public void showMembership(Class cls) {

            }

            @Override
            public void showClassEvents(Class cls) {

            }

            @Override
            public void showEditClass(Class cls) {
                showManagement(cls);
            }
        };
    }
}
