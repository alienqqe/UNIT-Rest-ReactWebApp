package sk.upjs.ics.ui.admin.users;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import lombok.Setter;
import sk.upjs.ics.users.User;


public class AdminUserItemController {
    @FXML
    public Label fullNameLabel;

    @FXML
    public Label emailLabel;

    @FXML
    public Label roleChipLabel;

    @FXML
    private Button yearRegistrationsButton;

    @FXML
    private Button coursesButton;

    @FXML
    private Button editButton;

    @FXML
    private Button deleteButton;


    private User user;

    @Setter
    private AdminUserCrudActions crud;

    @Setter
    private AdminUserNavActions nav;

    public void setData(User user) {
        this.user = user;

        fullNameLabel.setText(user.name() + " " + user.surname());
        emailLabel.setText(user.email());
        roleChipLabel.setText(String.valueOf(user.role()));

        switch (user.role()) {
            case ADMIN -> {
                yearRegistrationsButton.setVisible(false);
                coursesButton.setVisible(false);
            }
            case INSTRUCTOR -> {
                yearRegistrationsButton.setVisible(false);
                yearRegistrationsButton.setManaged(false);
            }
            case STUDENT -> {
                coursesButton.setVisible(false);
                coursesButton.setManaged(false);
            }
        }
    }

    @FXML
    public void onYearRegistrationsButtonAction(ActionEvent actionEvent) {
        if (nav != null) {
            nav.showYearRegistration(user);
        }
    }

    @FXML
    public void onCoursesButtonAction(ActionEvent actionEvent) {
        if (nav != null) {
            nav.showCourses(user);
        }
    }

    @FXML
    public void onEditButtonAction(ActionEvent actionEvent) {
        if (nav != null) {
            nav.showEditUser(user);
        }
    }

    @FXML
    public void onDeleteButtonAction(ActionEvent actionEvent) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Do you want to delete user: " + user.name() + " " + user.surname() + " (" + user.email() + ")?",
                ButtonType.YES, ButtonType.CANCEL
        );
        confirm.initOwner(fullNameLabel.getScene().getWindow());
        confirm.initModality(Modality.APPLICATION_MODAL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES && crud != null) {
                crud.delete(user);
            }
        });
    }
}
