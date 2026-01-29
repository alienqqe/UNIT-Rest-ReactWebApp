package sk.upjs.ics;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import sk.upjs.ics.ui.security.AuthController;

import java.io.IOException;
import java.util.Locale;
import java.util.ResourceBundle;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        var authLoader = new FXMLLoader(getClass().getResource("./ui/security/auth.fxml"));
        Parent authRoot = authLoader.load();

        AuthController authController = authLoader.getController();

        Runnable showMain = () -> {
            Locale locale = Locale.ENGLISH;
            ResourceBundle bundle = ResourceBundle.getBundle("sk.upjs.ics.i18n.messages", locale);
            FXMLLoader loader = new FXMLLoader(getClass().getResource("./ui/view.fxml"), bundle);
            Parent root;
            try {
                root = loader.load();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            stage.setScene(new Scene(root, 1450, 750));
            stage.centerOnScreen();
        };
        authController.setOnLoginSuccess(showMain);

        stage.setScene(new Scene(authRoot, 400, 250));
        stage.setTitle("UNIT - Sign in");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}