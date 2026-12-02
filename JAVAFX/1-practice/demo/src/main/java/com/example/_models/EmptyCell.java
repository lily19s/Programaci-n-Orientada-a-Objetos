package com.example._models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmptyCell extends CalendarCell {

    @Override
    public String getLabel() {
        return "";
    }

    @Override
    public LocalDate getDate() {
        return null;
    }

    @Override
    public boolean isSelectable() {
        return false;
    }

    @Override
    public List<DashboardTask> getTasks() {
        return new ArrayList<>();
    }

    @Override
    public ArrayList<String> getStyleClasses() {
        ArrayList<String> classes = super.getStyleClasses();
        classes.add("day-empty");
        return classes;
    }
}