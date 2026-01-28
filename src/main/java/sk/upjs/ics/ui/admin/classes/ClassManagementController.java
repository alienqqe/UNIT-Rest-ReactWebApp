package sk.upjs.ics.ui.admin.classes;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Setter;
import sk.upjs.ics.classes.Class;
import sk.upjs.ics.classes.ClassType;
import sk.upjs.ics.courses.Course;
import sk.upjs.ics.rooms.Room;
import sk.upjs.ics.ui.FeedbackActions;

import java.io.IOException;
import java.time.DayOfWeek;

public class ClassManagementController {

    @FXML
    private TextField capacityTextField;

    @FXML
    private ComboBox<ClassType> classTypeComboBox;

    @FXML
    private Label courseCompletionLabel;

    @FXML
    private Label courseSemesterLabel;

    @FXML
    private Label courseSubtitleLabel;

    @FXML
    private Label courseTitleLabel;

    @FXML
    private ComboBox<DayOfWeek> dayOfWeekComboBox;

    @FXML
    private TextField descriptionTextField;

    @FXML
    private TextField endsAtTextField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private Button managementButton;

    @FXML
    private VBox roomContainer;

    @FXML
    private Button roomRemoveButton;

    @FXML
    private Label roomSubtitleLabel;

    @FXML
    private Label roomTitleLabel;

    @FXML
    private TextField startsAtTextField;

    @FXML
    private Label titleLabel;

    @FXML
    private DatePicker validFromDatePicker;

    @FXML
    private DatePicker validToDatePicker;

    @Setter
    private AdminClassCrudActions crud;

    private final ClassModel model = new ClassModel(getFeedbackActions());

    @FXML
    void onCancelButtonAction(ActionEvent event) {
        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    void onManagementButtonAction(ActionEvent event) {
        Class cls = model.getCls();
        if (cls == null) {
            return;
        }

        if (model.getId() == null) {
            crud.createClass(cls);
        } else {
            crud.updateClass(cls);
        }

        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    void onRoomRemoveButton(ActionEvent event) {
        roomContainer.setVisible(false);
        model.setRoom(null);
        roomRemoveButton.setVisible(false);
        roomRemoveButton.setManaged(false);
    }

//    // TODO implement when merged
//    @FXML
//    void onRoomSelectButton(ActionEvent event) {
//        FXMLLoader loader = new FXMLLoader(getClass().getResource(""));
//        Parent root;
//        try {
//            root = loader.load();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//
//        Stage dialog = new Stage();
//        dialog.setTitle("Select room");
//        dialog.setScene(new Scene(root));
//
//        dialog.initModality(Modality.APPLICATION_MODAL);
//        dialog.initOwner(titleLabel.getScene().getWindow());

//        AdminRoomController controller = loader.getController();
//        controller.roomSelection();
//
//
//
//
//        controller.setCrud(myCrud);
//        controller.setCourse(course);
//        if (cls != null) {
//            dialog.setTitle("Edit course");
//            controller.setEditMode(cls);
//        }

//        dialog.showAndWait();
//    }

    @FXML
    void initialize() {
        classTypeComboBox.getItems().addAll(ClassType.values());
        classTypeComboBox.valueProperty().bindBidirectional(model.getTypeProperty());

        dayOfWeekComboBox.getItems().addAll(DayOfWeek.values());
        dayOfWeekComboBox.valueProperty().bindBidirectional(model.getDayOfWeekProperty());

        validFromDatePicker.valueProperty().bindBidirectional(model.getValidFromProperty());
        validToDatePicker.valueProperty().bindBidirectional(model.getValidToProperty());
        startsAtTextField.textProperty().bindBidirectional(model.getStartsAtProperty());
        endsAtTextField.textProperty().bindBidirectional(model.getEndsAtProperty());
        descriptionTextField.textProperty().bindBidirectional(model.getDescriptionProperty());
        capacityTextField.textProperty().bindBidirectional(model.getCapacityProperty());
    }

    public void setCourse(Course course) {
        model.setCourse(course);
        if (course != null) {
            courseTitleLabel.setText(course.name());
            courseSubtitleLabel.setText(course.code() + " • credits: " + course.credits());
            courseCompletionLabel.setText(course.completion().toString());
            courseSemesterLabel.setText(course.semester().toString());
        }
    }

    public void setRoom(Room room) {
        if (room != null) {
            roomContainer.setVisible(true);
            roomTitleLabel.setText(room.code());
            roomSubtitleLabel.setText(
                    room.location() + ((room.capacity() == null) ? "" : " • capacity: " + room.capacity())
            );
            roomRemoveButton.setVisible(true);
            roomRemoveButton.setManaged(true);
        }
    }

    public void setEditMode(Class cls) {
        titleLabel.setText("Edit class");
        managementButton.setText("Update");
        model.setEditMode(cls);
        setRoom(cls.room());
    }

    private FeedbackActions getFeedbackActions() {
        return new FeedbackActions() {
            @Override
            public void setErrorMessage(String m) {
                errorMessageLabel.setText(m);
                errorMessageLabel.setVisible(true);
                errorMessageLabel.setManaged(true);
            }
        };
    }
}
