package sk.upjs.ics.ui.admin.users;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;
import sk.upjs.ics.ui.FeedbackActions;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

public class UserManagementController {
    @FXML
    public Label titleLabel;

    @FXML
    public TextField nameField;

    @FXML
    public TextField surnameField;

    @FXML
    public TextField emailField;

    @FXML
    public ComboBox genderComboBox;

    @FXML
    public DatePicker birthdatePicker;

    @FXML
    public ComboBox roleComboBox;

    @FXML
    public CheckBox activeCheckBox;

    @FXML
    public Label errorMessageLabel;

    @FXML
    public Button managementButton;

    private final UserModel model = new UserModel(getFeedbackActions());

    @Setter
    private AdminUserCrudActions actions;

    @FXML
    void initialize() {
        genderComboBox.getItems().addAll(Gender.values());
        roleComboBox.getItems().addAll(Role.values());

        nameField.textProperty().bindBidirectional(model.getNameProperty());
        surnameField.textProperty().bindBidirectional(model.getSurnameProperty());
        emailField.textProperty().bindBidirectional(model.getEmailProperty());
        genderComboBox.valueProperty().bindBidirectional(model.getGenderProperty());
        roleComboBox.valueProperty().bindBidirectional(model.getRoleProperty());
        birthdatePicker.valueProperty().bindBidirectional(model.getBirthdateProperty());
        activeCheckBox.selectedProperty().bindBidirectional(model.getActiveProperty());

    }

    @FXML
    public void onCancelButtonAction(ActionEvent actionEvent) {
        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    public void onManagementButtonAction(ActionEvent actionEvent) {
        User user = model.getUser();
        if (user == null) {
            return;
        }

        if (model.getId() == null) {
            actions.create(user);
        }
        else {
            actions.update(user);
        }
        titleLabel.getScene().getWindow().hide();
    }

    public void setEditMode(User user) {
        titleLabel.setText("Edit user");
        managementButton.setText("Update");
        model.setEditMode(user);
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
