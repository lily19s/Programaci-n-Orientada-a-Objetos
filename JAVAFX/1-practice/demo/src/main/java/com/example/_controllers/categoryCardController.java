package com.example._controllers;

import java.util.Optional;

import com.example._core.Data;
import com.example._models.Category;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;

public class categoryCardController {

    @FXML
    private Label colorDot, name, colorCode, taskCount;

    private Category category;
    private settingsController settings;

    public void setCategory(Category category, settingsController settings) {
        this.category = category;
        this.settings = settings;

        colorDot.setStyle("-fx-background-color: " + category.getColor() + ";");
        name.setText(category.getName());
        colorCode.setText(category.getColor());

        int total = Data.countTasksOf(category);
        taskCount.setText(total == 1 ? "1 tarea" : total + " tareas");
    }

    @FXML
    private void editCategory() {
        settings.startEdit(category);
    }

    @FXML
    private void deleteCategory() {
        int total = Data.countTasksOf(category);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar categoría");
        confirm.setHeaderText("¿Estás seguro de eliminar esta categoría?");
        confirm.setContentText(category.getName() + " tiene " + total
                + " tarea(s). Las tareas se conservarán sin categoría.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Data.removeCategory(category);
            settings.refresh();
        }
    }
}
