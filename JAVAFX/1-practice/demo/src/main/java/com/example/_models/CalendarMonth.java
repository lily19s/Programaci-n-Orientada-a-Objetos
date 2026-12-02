package com.example._models;

import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CalendarMonth {

    private static final Locale LOCALE = Locale.forLanguageTag("es-MX");

    private final YearMonth month;
    private final ArrayList<CalendarCell> cells = new ArrayList<>();

    public CalendarMonth(YearMonth month, ArrayList<DashboardTask> tasks) {
        this.month = month;
        build(tasks);
    }

    private void build(ArrayList<DashboardTask> tasks) {
        
        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;

        for (int i = 0; i < offset; i++) {
            cells.add(new EmptyCell());
        }

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            DayCell cell = new DayCell(month.atDay(day));
            for (DashboardTask task : tasks) {
                cell.addIfDue(task);
            }
            cells.add(cell);
        }

        while (cells.size() % 7 != 0) {
            cells.add(new EmptyCell());
        }
    }

    public YearMonth getMonth() {
        return month;
    }

    public List<CalendarCell> getCells() {
        return new ArrayList<>(cells);
    }

    public String getTitle() {
        String name = month.getMonth().getDisplayName(TextStyle.FULL, LOCALE);
        return name.substring(0, 1).toUpperCase() + name.substring(1) + " " + month.getYear();
    }

    public int getTaskCount() {
        int total = 0;
        for (CalendarCell cell : cells) {
            total += cell.getTasks().size();
        }
        return total;
    }

    public int getOverdueCount() {
        int total = 0;
        for (CalendarCell cell : cells) {
            for (DashboardTask task : cell.getTasks()) {
                if (task.isOverdue()) {
                    total++;
                }
            }
        }
        return total;
    }
}