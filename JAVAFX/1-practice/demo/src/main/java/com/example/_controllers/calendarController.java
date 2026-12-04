package com.example._controllers;

import java.io.IOException;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.example._core.Session;
import com.example._models.CalendarCell;
import com.example._models.CalendarMonth;
import com.example._models.DashboardTask;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class calendarController {

    private static final int MAX_CHIPS = 2;
    private static final double HEADER_PERCENT = 6;
    private static final String[] WEEK_DAYS = { "Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom" };
    private static final Locale LOCALE = Locale.forLanguageTag("es-MX");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy",
            LOCALE);

    private static YearMonth rememberedMonth = YearMonth.now();
    private static LocalDate rememberedDay = LocalDate.now();

    @FXML
    private Label monthSummary, selectedDayLabel, daySummary, emptyDayLabel;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private VBox dayTasks;

    @FXML
    private ComboBox<String> monthBox;

    @FXML
    private ComboBox<Integer> yearBox;

    @FXML
    private ComboBox<Integer> dayBox;

    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private boolean updating = false;

    @FXML
    private void initialize() {
        for (Month m : Month.values()) {
            String name = m.getDisplayName(TextStyle.FULL, LOCALE);
            monthBox.getItems().add(name.substring(0, 1).toUpperCase() + name.substring(1));
        }

        for (int year = 2000; year <= 2100; year++) {
            yearBox.getItems().add(year);
        }

        monthBox.setOnAction(e -> jumpToMonthAndYear());
        yearBox.setOnAction(e -> jumpToMonthAndYear());

        dayBox.setOnAction(e -> {
            Integer day = dayBox.getValue();
            if (!updating && day != null) {
                selectedDate = currentMonth.atDay(Math.min(day, currentMonth.lengthOfMonth()));
                refresh();
            }
        });

        currentMonth = rememberedMonth;
        selectedDate = rememberedDay;
        refresh();
    }

    @FXML
    private void previousMonth() {
        moveTo(currentMonth.minusMonths(1));
    }

    @FXML
    private void nextMonth() {
        moveTo(currentMonth.plusMonths(1));
    }

    @FXML
    private void previousYear() {
        moveTo(currentMonth.minusYears(1));
    }

    @FXML
    private void nextYear() {
        moveTo(currentMonth.plusYears(1));
    }

    @FXML
    private void goToday() {
        currentMonth = YearMonth.now();
        selectedDate = LocalDate.now();
        refresh();
    }

    private void jumpToMonthAndYear() {
        int monthIndex = monthBox.getSelectionModel().getSelectedIndex();
        Integer year = yearBox.getValue();

        if (updating || monthIndex < 0 || year == null) {
            return;
        }
        moveTo(YearMonth.of(year, monthIndex + 1));
    }

    private void moveTo(YearMonth month) {
        currentMonth = month;
        selectedDate = month.atDay(Math.min(selectedDate.getDayOfMonth(), month.lengthOfMonth()));
        refresh();
    }

    private void syncControls() {
        updating = true;
        monthBox.getSelectionModel().select(currentMonth.getMonthValue() - 1);
        yearBox.setValue(currentMonth.getYear());

        int days = currentMonth.lengthOfMonth();
        if (dayBox.getItems().size() != days) {
            dayBox.getItems().clear();
            for (int d = 1; d <= days; d++) {
                dayBox.getItems().add(d);
            }
        }
        dayBox.setValue(selectedDate.getDayOfMonth());
        updating = false;
    }

    private void refresh() {
        rememberedMonth = currentMonth;
        rememberedDay = selectedDate;
        syncControls();
        drawMonth();
        showDay();
    }

    private void drawMonth() {
        calendarGrid.getChildren().clear();
        calendarGrid.getRowConstraints().clear();
        calendarGrid.getColumnConstraints().clear();

        for (int i = 0; i < 7; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 7);
            column.setHgrow(Priority.ALWAYS);
            calendarGrid.getColumnConstraints().add(column);
        }

        RowConstraints headerRow = new RowConstraints();
        headerRow.setMinHeight(0);
        headerRow.setPercentHeight(HEADER_PERCENT);
        calendarGrid.getRowConstraints().add(headerRow);

        for (int i = 0; i < 7; i++) {
            Label weekDay = new Label(WEEK_DAYS[i]);
            weekDay.getStyleClass().add("weekday-label");
            weekDay.setMaxWidth(Double.MAX_VALUE);
            weekDay.setAlignment(Pos.CENTER);
            calendarGrid.add(weekDay, i, 0);
        }

        CalendarMonth month = new CalendarMonth(currentMonth, Session.visibleTasks());
        List<CalendarCell> cells = month.getCells();

        int weeks = cells.size() / 7;
        for (int i = 0; i < weeks; i++) {
            RowConstraints row = new RowConstraints();
            row.setMinHeight(0);
            row.setPercentHeight((100.0 - HEADER_PERCENT) / weeks);
            row.setVgrow(Priority.ALWAYS);
            calendarGrid.getRowConstraints().add(row);
        }

        int index = 0;
        for (CalendarCell cell : cells) {
            calendarGrid.add(buildCell(cell), index % 7, index / 7 + 1);
            index++;
        }

        int total = month.getTaskCount();
        int overdue = month.getOverdueCount();
        String summary = total + (total == 1 ? " tarea" : " tareas") + " este mes";
        if (overdue > 0) {
            summary += " · " + overdue + (overdue == 1 ? " vencida" : " vencidas");
        }
        monthSummary.setText(summary);
    }

    private VBox buildCell(CalendarCell cell) {
        VBox box = new VBox(2);
        box.getStyleClass().addAll(cell.getStyleClasses());
        box.setMinSize(0, 0);
        box.setPrefSize(0, 0);
        box.setMaxWidth(Double.MAX_VALUE);
        box.setMaxHeight(Double.MAX_VALUE);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(box.widthProperty());
        clip.heightProperty().bind(box.heightProperty());
        box.setClip(clip);

        if (!cell.isSelectable()) {
            return box;
        }

        LocalDate date = cell.getDate();
        if (date.equals(selectedDate)) {
            box.getStyleClass().add("day-selected");
        }

        Label number = new Label(cell.getLabel());
        number.getStyleClass().add("day-number");

        List<DashboardTask> tasks = sortByPriority(cell.getTasks());

        HBox header = new HBox(number);
        header.setMinHeight(Region.USE_PREF_SIZE);
        if (tasks.stream().anyMatch(DashboardTask::isOverdue)) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label warning = new Label("\u26A0");
            warning.getStyleClass().add("day-warning");
            header.getChildren().addAll(spacer, warning);
        }
        box.getChildren().add(header);

        for (int i = 0; i < tasks.size() && i < MAX_CHIPS; i++) {
            box.getChildren().add(buildChip(tasks.get(i)));
        }

        if (tasks.size() > MAX_CHIPS) {
            Label more = new Label("+" + (tasks.size() - MAX_CHIPS) + " más");
            more.getStyleClass().add("chip-more");
            HBox moreRow = new HBox(more);
            moreRow.setAlignment(Pos.CENTER_RIGHT);
            moreRow.setMinHeight(Region.USE_PREF_SIZE);
            box.getChildren().add(moreRow);
        }

        box.setOnMouseClicked(event -> {
            selectedDate = date;
            refresh();
        });

        return box;
    }

    private List<DashboardTask> sortByPriority(List<DashboardTask> tasks) {
        List<DashboardTask> sorted = new ArrayList<>(tasks);
        sorted.sort(
                Comparator.comparingInt((DashboardTask t) -> t.getPriority() == null ? -1 : t.getPriority().ordinal())
                        .reversed());
        return sorted;
    }

    private Label buildChip(DashboardTask task) {
        Label chip = new Label(task.getTitle());
        chip.getStyleClass().add("chip");
        chip.setMinWidth(0);
        chip.setMaxWidth(Double.MAX_VALUE);

        Tooltip tooltip = new Tooltip(task.getTitle() + "\n" + task.getStatus());
        tooltip.setShowDelay(Duration.millis(200));
        tooltip.setWrapText(true);
        tooltip.setMaxWidth(260);
        chip.setTooltip(tooltip);

        if (task.isCompleted()) {
            chip.getStyleClass().add("chip-done");
        } else if (task.isOverdue()) {
            chip.getStyleClass().add("chip-overdue");
        } else {
            chip.getStyleClass().add("chip-pending");
        }
        return chip;
    }

    private void showDay() {
        String text = DAY_FORMAT.format(selectedDate);
        selectedDayLabel.setText(text.substring(0, 1).toUpperCase() + text.substring(1));

        dayTasks.getChildren().clear();

        int total = 0;
        int overdue = 0;

        List<DashboardTask> dayList = new ArrayList<>();
        for (DashboardTask task : Session.visibleTasks()) {
            if (task.isDueOn(selectedDate)) {
                dayList.add(task);
            }
        }

        for (DashboardTask task : sortByPriority(dayList)) {
            total++;

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/dashboardCard.fxml"));
                VBox card = loader.load();

                dashboardCardContollers controller = loader.getController();
                controller.setTaskInfo(task);
                controller.setOnStatusChanged(this::refresh);

                if (task.isOverdue()) {
                    overdue++;
                    card.getStyleClass().add("overdue-card");
                    Label badge = new Label("Vencida");
                    badge.getStyleClass().add("overdue-badge");
                    card.getChildren().add(0, badge);
                }

                dayTasks.getChildren().add(card);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        String summary = "";
        if (total > 0) {
            summary = total + (total == 1 ? " tarea" : " tareas");
            if (overdue > 0) {
                summary += " · " + overdue + (overdue == 1 ? " vencida" : " vencidas");
            }
        }
        daySummary.setText(summary);

        boolean empty = total == 0;
        emptyDayLabel.setVisible(empty);
        emptyDayLabel.setManaged(empty);
    }
}