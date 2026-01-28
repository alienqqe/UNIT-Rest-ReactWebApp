package sk.upjs.ics.ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import java.util.Locale;


public class SettingsController {

    @FXML
    private Button darkButton;

    @FXML
    private Button enButton;

    @FXML
    private Button lightButton;

    @FXML
    private Button skButton;

    private Stage stage;

    private Controller controller;

    public void init(Stage stage) {
        this.stage = stage;
    }

    public void setMainController(Controller controller) {
        this.controller = controller;
    }

    @FXML
    void onSkButtonAction(ActionEvent event) {
        I18N.setLocale(Locale.of("sk"));
        enButton.getStyleClass().remove("courses-tab--active");
        skButton.getStyleClass().add("courses-tab--active");
        controller.refreshTexts();
    }

    @FXML
    void onEnButtonAction(ActionEvent event) {
        I18N.setLocale(Locale.ENGLISH);
        skButton.getStyleClass().remove("courses-tab--active");
        enButton.getStyleClass().add("courses-tab--active");
        controller.refreshTexts();
    }

    @FXML
    void onLightButtonAction(ActionEvent event) {
        darkButton.getStyleClass().remove("courses-tab--active");
        lightButton.getStyleClass().add("courses-tab--active");
        controller.setLightTheme();
    }

    @FXML
    void onDarkButtonAction(ActionEvent event) {
        lightButton.getStyleClass().remove("courses-tab--active");
        darkButton.getStyleClass().add("courses-tab--active");
        controller.setDarkTheme();
    }
}
