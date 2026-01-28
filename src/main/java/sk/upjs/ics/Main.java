package sk.upjs.ics;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.ResourceBundle;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Locale locale = Locale.ENGLISH;
        ResourceBundle bundle = ResourceBundle.getBundle("sk.upjs.ics.i18n.messages", locale);
        var loader = new FXMLLoader(getClass().getResource("./ui/view.fxml"), bundle);
        Parent root = loader.load();

        var scene = new Scene(root, 1450, 700);
        stage.setTitle("UNIT");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}