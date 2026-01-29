package sk.upjs.ics.ui.timetable;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class TimetableItemController {

    @FXML
    private VBox itemContainer;

    @FXML
    private Label timetableCourseNameLabel;

    @FXML
    private Label timetableStatisticsLabel;

    @FXML
    private Label timetableTypeLabel;

    @FXML
    private java.util.ResourceBundle resources;


    public void setData(TimetableItemData data, Pane dayPane) {
        itemContainer.maxWidthProperty().bind(dayPane.widthProperty());
        itemContainer.prefWidthProperty().bind(dayPane.widthProperty());

        itemContainer.setLayoutY(data.layoutY());
        itemContainer.setPrefHeight(data.prefHeight());

        timetableCourseNameLabel.setText(data.event().course().name());
        var tf = java.time.format.DateTimeFormatter.ofPattern("HH:mm");
        String start = data.event().startsAt().format(tf);
        String end = data.event().endsAt().format(tf);

        String room = (data.event().room() == null) ? resources.getString("timetable.item.online") : data.event().room().code();
        timetableStatisticsLabel.setText(java.text.MessageFormat.format(resources.getString("timetable.item.stats"), data.event().course().code(), start, end, room));

        if (data.event().canceled()) {
            timetableTypeLabel.setText("CANCELED");
            return;
        }
        String style = null;
        switch (data.event().type()) {
            case LECTURE -> style = "chip--blue";
            case PRACTICE -> style = "chip--green";
            case SEMINAR -> style = "chip--purple";
            case CONSULTATION -> style = "chip--teal";
            case TEST -> style = "chip--yellow";
            case EXAM -> style = "chip--red";
        }
        timetableTypeLabel.setText(resources.getString("timetable.type." + data.event().type().name()));
        timetableTypeLabel.getStyleClass().add(style);
    }
}
