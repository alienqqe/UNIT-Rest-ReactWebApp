package sk.upjs.ics.ui.timetable;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sk.upjs.ics.Factory;
import sk.upjs.ics.calendar.CalendarUtil;
import sk.upjs.ics.security.Auth;
import sk.upjs.ics.ui.Refreshable;

import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class TimetableController implements Refreshable {

    @FXML
    private Button collisionButton;

    @FXML
    private Region collisionDot;

    @FXML
    private Label collisionLabel;

    @FXML
    private Label fridayDateLabel;

    @FXML
    private Pane fridayPane;

    @FXML
    private Label mondayDateLabel;

    @FXML
    private Pane mondayPane;

    @FXML
    private Label statisticsLabel;

    @FXML
    private Label thursdayDateLabel;

    @FXML
    private Pane thursdayPane;

    @FXML
    private VBox timePane;

    @FXML
    private GridPane timetableGrid;

    @FXML
    private Label tuesdayDateLabel;

    @FXML
    private Pane tuesdayPane;

    @FXML
    private Label wednesdayDateLabel;

    @FXML
    private Pane wednesdayPane;

    @FXML
    private Label weekTitleLabel;

    @FXML
    private ResourceBundle resources;

    private static final int TIMETABLE_START_MINUTE = 420; // 07:00
    private static final int TIMETABLE_END_MINUTE = 1230; // 20:30
    private static final int TOTAL_MINUTES = TIMETABLE_END_MINUTE - TIMETABLE_START_MINUTE;

    private final TimetableService timetableService = Factory.INSTANCE.getTimetableService();

    private LocalDate selectedMonday;
    private final Map<LocalDate, TimetableData> timetableCache = new HashMap<>();

    @FXML
    private void initialize() {
        mondayPane.heightProperty().addListener((obs, o, n) -> renderTimetable());
        selectedMonday = CalendarUtil.toMonday(LocalDate.now());
        if (timetableService instanceof TimetableServiceImpl t) {
            t.setTimetableStartMinute(TIMETABLE_START_MINUTE);
        }
        // ???
        refresh();
    }

    @FXML
    void onNextWeekButtonAction(ActionEvent event) {
        selectedMonday = selectedMonday.plusWeeks(1);
        refresh();
    }

    @FXML
    void onPrevWeekButtonAction(ActionEvent event) {
        selectedMonday = selectedMonday.minusWeeks(1);
        refresh();
    }

    @FXML
    void onThisWeekButtonAction(ActionEvent event) {
        selectedMonday = CalendarUtil.toMonday(LocalDate.now());
        refresh();
    }

    private void invalidateCache() {
        timetableCache.clear();
    }

    // TODO fix refreshing
    @Override
    public void refresh() {
        invalidateCache();
        long currentUserId = Auth.INSTANCE.getPrincipal().getId();
        TimetableData data = timetableCache.get(selectedMonday);
        if (data == null) {
            data = timetableService.getTimetableDataForUserAndWeekContainsDate(currentUserId, selectedMonday);
            timetableCache.put(selectedMonday, data);
        }

        if (selectedMonday.equals(CalendarUtil.toMonday(LocalDate.now()))) {
            weekTitleLabel.setText(resources.getString("timetable.week.title.current"));
        } else {
            weekTitleLabel.setText(resources.getString("timetable.week.title.selected"));
        }
        if (data.weekNumber() != null) {
            statisticsLabel.setText(java.text.MessageFormat.format(resources.getString("timetable.week.stats.week"), data.weekNumber()));
        } else {
            statisticsLabel.setText(resources.getString("timetable.week.stats.nonSemester"));
        }
        Label[] dateLabels = {mondayDateLabel, tuesdayDateLabel, wednesdayDateLabel, thursdayDateLabel, fridayDateLabel};
        for (int i = 0; i < 5; i++) {
            dateLabels[i].setText(selectedMonday.plusDays(i).format(DateTimeFormatter.ofPattern("dd MMM", resources.getLocale())));
        }

        // collisions

        renderTimetable();
    }

    private void renderTimetable() {
        if (mondayPane.getHeight() <= 0) {
            return;
        }

        TimetableData data = timetableCache.get(selectedMonday);
        timetableService.computeLayout(data.timetableItems(), mondayPane.getHeight() / TOTAL_MINUTES);

        Pane[] dayPanes = {mondayPane, tuesdayPane, wednesdayPane, thursdayPane, fridayPane};
        Arrays.stream(dayPanes).forEach(p -> p.getChildren().clear());
        for (Map.Entry<DayOfWeek, List<TimetableItemData>> entry : data.timetableItems().entrySet()) {
            if (entry.getKey().equals(DayOfWeek.SATURDAY) || entry.getKey().equals(DayOfWeek.SUNDAY)) {
                continue;
            }
            Pane dayPane = dayPanes[entry.getKey().getValue() - 1];
            for (TimetableItemData itemData : entry.getValue()) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("./timetable-item.fxml"), resources);
                Parent root;
                try {
                    root = loader.load();
                } catch (IOException e) {
                    throw new IllegalArgumentException();
                }

                TimetableItemController controller = loader.getController();
                controller.setData(itemData, dayPane);

                dayPane.getChildren().add(root);
            }
        }
    }
}
