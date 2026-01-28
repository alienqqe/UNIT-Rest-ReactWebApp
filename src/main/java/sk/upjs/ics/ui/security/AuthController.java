package sk.upjs.ics.ui.security;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.security.AuthService;
import sk.upjs.ics.ui.MainNavActions;

public class AuthController {
    @FXML
    private TextField emailField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private PasswordField passwordField;

    @FXML
    void onSignInButtonAction(ActionEvent event) {

    }

    private final AuthService authService = Factory.INSTANCE.getAuthService();

    @Setter
    private MainNavActions nav;

    @FXML
    public void onSignInAction(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            setErrorMessage("Email and password is required");
            return;
        }

        try {
            authService.login(email, password);
            nav.showHome();
        } catch (AuthenticationException e) {
            setErrorMessage("Invalid email or password");
        }
    }

    private void setErrorMessage(String message) {
        errorMessageLabel.setVisible(true);
        errorMessageLabel.setText(message);
    }
}