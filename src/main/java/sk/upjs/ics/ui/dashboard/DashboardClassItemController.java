package sk.upjs.ics.ui.dashboard;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.text.MessageFormat;
import java.time.format.DateTimeFormatter;

public class DashboardClassItemController {

    @FXML
    private Label absencesLabel;

    @FXML
    private Label codeLabel;

    @FXML
    private Label instructorNameLabel;

    @FXML
    private Label nameLabel;

    @FXML
    private Label rangeWarningLabel;

    @FXML
    private Label roomLabel;

    @FXML
    private Label timeLabel;

    @FXML
    private Label typeLabel;

    @FXML
    private java.util.ResourceBundle resources;


    public void setData(DashboardClassRow row) {
        var locale = resources.getLocale();
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale);
        String start = row.event().startsAt().format(timeFormatter);
        String end = row.event().endsAt().format(timeFormatter);
        timeLabel.setText(MessageFormat.format(resources.getString("dashboard.class.time.range"), start, end));
        nameLabel.setText(row.event().course().name());
        codeLabel.setText(row.event().course().code());
        typeLabel.setText(resources.getString("dashboard.class.type." + row.event().type().name()));
        roomLabel.setText(row.event().room() == null ? resources.getString("dashboard.event.online") : row.event().room().code());
        String instructorFullName = row.instructor().name() + " " + row.instructor().surname();
        if (row.moreThanOneInstructor()) {
            instructorFullName = MessageFormat.format(
                    resources.getString("dashboard.class.instructors.more"),
                    instructorFullName
            );
        }
        instructorNameLabel.setText(instructorFullName);
        Integer permittedAbsences = row.event().course().classAbsences().get(row.event().cls().type());
        String permittedAbsencesStr = (permittedAbsences == null)
                ? resources.getString("dashboard.class.absences.unlimited")
                : String.valueOf(permittedAbsences);
        String usedAbsencesStr = String.valueOf(row.absences());
        absencesLabel.setText(MessageFormat.format(
                resources.getString("dashboard.class.absences"),
                usedAbsencesStr, permittedAbsencesStr
        ));
        if (permittedAbsences == null || row.absences() < 0.8 * permittedAbsences) {
            absencesLabel.getStyleClass().add("chip--green");
            rangeWarningLabel.setText(resources.getString("dashboard.class.range.safe"));
        } else if (row.absences() < permittedAbsences) {
            absencesLabel.getStyleClass().add("chip--yellow");
            rangeWarningLabel.setText(resources.getString("dashboard.class.range.warning"));
        } else {
            absencesLabel.getStyleClass().add("chip--red");
            rangeWarningLabel.setText(resources.getString("dashboard.class.range.danger"));
        }
    }
}
