package com.example._models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DayCell extends CalendarCell {

    private final LocalDate date;
    private final ArrayList<DashboardTask> tasks = new ArrayList<>();

    public DayCell(LocalDate date) {
        this.date = date;
    }
//
    public boolean addIfDue(DashboardTask task) {
        if (task.isDueOn(date)) {
            tasks.add(task);
            return true;
        }
        return false;
    }

    public int getTaskCount() {
        return tasks.size();
    }

    public int getOverdueCount() {
        int total = 0;
        for (DashboardTask task : tasks) {
            if (task.isOverdue()) {
                total++;
            }
        }
        return total;
    }

    public boolean hasOverdue() {
        return getOverdueCount() > 0;
    }

    public boolean isToday() {
        return date.equals(LocalDate.now());
    }

    @Override
    public String getLabel() {
        return String.valueOf(date.getDayOfMonth());
    }

    @Override
    public LocalDate getDate() {
        return date;
    }

    @Override
    public boolean isSelectable() {
        return true;
    }

    @Override
    public List<DashboardTask> getTasks() {
        return new ArrayList<>(tasks);
    }

    @Override
    public ArrayList<String> getStyleClasses() {
        ArrayList<String> classes = super.getStyleClasses();
        if (isToday()) {
            classes.add("day-today");
        }
        if (hasOverdue()) {
            classes.add("day-has-overdue");
        }
        return classes;
    }
}