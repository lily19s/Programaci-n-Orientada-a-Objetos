package com.example._models;

import java.time.LocalDate;

public interface Schedulable {

    LocalDate getDueDate();

    boolean isCompleted();

    default boolean isDueOn(LocalDate day) {
        return getDueDate() != null && getDueDate().equals(day);
    }

    default boolean isOverdue(LocalDate today) {
        LocalDate due = getDueDate();
        return !isCompleted() && due != null && due.isBefore(today);
    }

    default boolean isOverdue() {
        return isOverdue(LocalDate.now());
    }
}