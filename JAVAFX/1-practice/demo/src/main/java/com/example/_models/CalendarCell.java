package com.example._models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class CalendarCell {

    public abstract String getLabel();

    public abstract LocalDate getDate();

    public abstract boolean isSelectable();

    public abstract List<DashboardTask> getTasks();

    public ArrayList<String> getStyleClasses() {
        
        ArrayList<String> classes = new ArrayList<>();
        
        classes.add("day-cell");
        
        return classes;
    }
}