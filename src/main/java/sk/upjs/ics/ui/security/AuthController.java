package sk.upjs.ics.ui.security;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import lombok.Setter;
import sk.upjs.ics.Factory;
import sk.upjs.ics.exceptions.AuthenticationException;
import sk.upjs.ics.exceptions.NotFoundException;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.security.AuthService;
import sk.upjs.ics.security.Principal;

public class AuthController {
    @FXML
    private TextField emailField;

    @FXML
    private Label errorMessageLabel;

    @FXML
    private PasswordField passwordField;

    private final AuthService authService = Factory.INSTANCE.getAuthService();

    @Setter
    private Runnable onLoginSuccess;

    @FXML
    void onSignInButtonAction(ActionEvent event) {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            setErrorMessage("Email and password is required");
            return;
        }

        Principal principal;
        try {
            principal = authService.authenticateUser(email, password);
        } catch (AuthenticationException | NotFoundException e) {
            setErrorMessage("Invalid email or password");
            return;
        }

        Auth.INSTANCE.setPrincipal(principal);
        if (onLoginSuccess != null) {
            onLoginSuccess.run();
        }
    }

    private void setErrorMessage(String message) {
        errorMessageLabel.setVisible(true);
        errorMessageLabel.setText(message);
    }
}