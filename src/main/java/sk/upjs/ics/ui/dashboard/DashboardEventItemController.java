package sk.upjs.ics.ui.dashboard;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import sk.upjs.ics.events.Event;

import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;

public class DashboardEventItemController {

    @FXML
    private Label dateLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label roomLabel;

    @FXML
    private Label typeLabel;

    @FXML
    private java.util.ResourceBundle resources;


    public void setData(Event event) {
        var locale = resources.getLocale();

        nameLabel.setText(event.course().name());

        String day = event.date().format(DateTimeFormatter.ofPattern("EEE", locale));
        String date = event.date().format(DateTimeFormatter.ofPattern("dd MMM", locale));
        String time = event.startsAt().format(DateTimeFormatter.ofPattern("HH:mm", locale));

        dateLabel.setText(MessageFormat.format(resources.getString("dashboard.event.datetime"), day, date, time));
        roomLabel.setText(event.room() == null ? resources.getString("dashboard.event.online") : MessageFormat.format(resources.getString("dashboard.event.room"), event.room().code()));
        typeLabel.setText(resources.getString("dashboard.event.type." + event.type().name()));
        String style = null;
        switch (event.type()) {
            case CONSULTATION -> style = "chip--teal";
            case TEST -> style = "chip--yellow";
            case EXAM -> style = "chip--red";
        }
        typeLabel.getStyleClass().add(style);
    }
}
