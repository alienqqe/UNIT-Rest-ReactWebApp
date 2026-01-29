package sk.upjs.ics.ui.admin.users;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;
import sk.upjs.ics.ui.FeedbackActions;
import sk.upjs.ics.users.Gender;
import sk.upjs.ics.users.Role;
import sk.upjs.ics.users.User;

import java.util.ResourceBundle;

import java.util.List;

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
    public ComboBox<Gender> genderComboBox;

    @FXML
    public DatePicker birthdatePicker;

    @FXML
    public ComboBox<Role> roleComboBox;

    @FXML
    public CheckBox activeCheckBox;

    @FXML
    public Label errorMessageLabel;

    @FXML
    public Button managementButton;

    @FXML
    private ResourceBundle resources;

    private UserModel model;

    @Setter
    private AdminUserCrudActions actions;

    @FXML
    void initialize() {
        model = new UserModel(getFeedbackActions(), resources);
        genderComboBox.getItems().addAll(Gender.values());
        roleComboBox.getItems().addAll(List.of(Role.STUDENT, Role.INSTRUCTOR));
        genderComboBox.setConverter(new javafx.util.StringConverter<Gender>() {
            @Override
            public String toString(Gender gender) {
                return gender == null ? "" : resources.getString("gender." + gender.name());
            }

            @Override
            public Gender fromString(String string) {
                return null;
            }
        });
        genderComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Gender item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("gender." + item.name()));
            }
        });
        genderComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Gender item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("gender." + item.name()));
            }
        });
        roleComboBox.setConverter(new javafx.util.StringConverter<Role>() {
            @Override
            public String toString(Role role) {
                return role == null ? "" : resources.getString("role." + role.name());
            }

            @Override
            public Role fromString(String string) {
                return null;
            }
        });
        roleComboBox.setCellFactory(listView -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Role item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("role." + item.name()));
            }
        });
        roleComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Role item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : resources.getString("role." + item.name()));
            }
        });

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
        titleLabel.setText(resources.getString("admin.users.management.title.edit"));
        managementButton.setText(resources.getString("admin.users.management.button.update"));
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
