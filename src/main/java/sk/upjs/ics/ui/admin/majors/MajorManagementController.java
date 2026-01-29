package sk.upjs.ics.ui.admin.majors;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import lombok.Setter;
import sk.upjs.ics.majors.Major;
import sk.upjs.ics.ui.FeedbackActions;

import java.util.ResourceBundle;

public class MajorManagementController {
    @FXML
    public Label titleLabel;

    @FXML
    public TextField nameLabel;

    @FXML
    public TextField codeLabel;

    @FXML
    public TextField yearOfStudyLabel;

    @FXML
    public Label errorMessageLabel;

    @FXML
    public Button managmenetButton;

    @FXML
    private ResourceBundle resources;

    private MajorModel model;

    @Setter
    private AdminMajorCrudActions actions;

    @FXML
    void initialize() {
        model = new MajorModel(getFeedbackActions(), resources);
        nameLabel.textProperty().bindBidirectional(model.getNameProperty());
        codeLabel.textProperty().bindBidirectional(model.getCodeProperty());
        yearOfStudyLabel.textProperty().bindBidirectional(model.getYearsOfStudyProperty());
    }

    @FXML
    public void onCancelButtonAction(ActionEvent actionEvent) {
        titleLabel.getScene().getWindow().hide();
    }

    @FXML
    public void onManagementButtonAction(ActionEvent actionEvent) {
        Major major = model.getMajor();
        if (major == null) {
            return;
        }

        if (model.getId() == null) {
            actions.create(major);
        }
        else {
            actions.update(major);
        }
        titleLabel.getScene().getWindow().hide();
    }

    public void setEditMode(Major major) {
        titleLabel.setText(resources.getString("admin.majors.management.title.edit"));
        managmenetButton.setText(resources.getString("admin.majors.management.button.update"));
        model.setEditMode(major);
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
