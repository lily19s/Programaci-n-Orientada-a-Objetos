package com.example._controllers;

import java.io.IOException;
import java.util.Date;

import com.example._core.ColorUtil;
import com.example._core.Data;
import com.example._enums.Priority;
import com.example._models.Category;
import com.example._models.DashboardTask;
import com.example._models.TeamMember;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class settingsController {

    private static final String DEFAULT_COLOR = "#b3adbe";

    @FXML
    private VBox categoriesContainer, previewBox;
    @FXML
    private Label totalCategories, emptyLabel, editorTitle;
    @FXML
    private TextField nameField;
    @FXML
    private ColorPicker colorPicker;
    @FXML
    private Button saveButton, cancelButton;

    private Category editCategory;

    @FXML
    private void initialize() {
        colorPicker.setValue(Color.web(DEFAULT_COLOR));

        nameField.textProperty().addListener((observable, oldText, newText) -> updatePreview());
        colorPicker.valueProperty().addListener((observable, oldColor, newColor) -> updatePreview());

        clearForm();
        buildList();
    }

    private void buildList() {
        categoriesContainer.getChildren().clear();

        for (Category category : Data.categories) {
            try {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/example/categoryCard.fxml"));

                javafx.scene.layout.HBox row = loader.load();

                categoryCardController controller = loader.getController();
                controller.setCategory(category, this);

                categoriesContainer.getChildren().add(row);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        totalCategories.setText(String.valueOf(Data.categories.size()));

        boolean empty = Data.categories.isEmpty();
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);

    }

    private void updatePreview() {

        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            name = "Nombre de categoría";
        }

        DashboardTask sample = new DashboardTask(
                "Diseñar pantalla de inicio",
                "Crear el diseño de la pantalla principal con sus componentes.",
                new Date(),
                Priority.HIGH);
        sample.setCategory(new Category(name, ColorUtil.toHex(colorPicker.getValue())));
        sample.setAssignee(new TeamMember("Diseñador", "Alex Solorio", "alexs@ejemplo.com"));

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/example/dashboardCard.fxml"));

            VBox card = loader.load();

            dashboardCardContollers controller = loader.getController();
            controller.setTaskInfo(sample);

            card.setMouseTransparent(true);

            previewBox.getChildren().setAll(card);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void startEdit(Category category) {
        editCategory = category;

        editorTitle.setText("Editar categoría");
        saveButton.setText("Guardar cambios");
        cancelButton.setVisible(true);
        cancelButton.setManaged(true);

        nameField.setText(category.getName());
        colorPicker.setValue(Color.web(category.getColor()));
        updatePreview();
    }

    public void refresh() {
        if (editCategory != null && !Data.categories.contains(editCategory)) {
            clearForm();
        }

        buildList();
    }

    @FXML
    private void save() {
        if (!validate()) {
            return;
        }

        String name = nameField.getText().trim();
        String color = ColorUtil.toHex(colorPicker.getValue());

        if (editCategory == null) {
            Data.addCategory(new Category(name, color));
        } else {
           
            editCategory.setName(name);
            editCategory.setColor(color);
            Data.save();
        }

        clearForm();
        buildList();
    }

    @FXML
    private void cancel() {
        clearForm();
    }

    private void clearForm() {
        editCategory = null;

        editorTitle.setText("Nueva categoría");
        saveButton.setText("Agregar categoría");
        cancelButton.setVisible(false);
        cancelButton.setManaged(false);

        nameField.clear();
        colorPicker.setValue(Color.web(DEFAULT_COLOR));
        updatePreview();
    }

    private boolean validate() {
        String errors = "";

        String name = nameField.getText() == null ? "" : nameField.getText().trim();

        if (name.isEmpty()) {
            errors += "- El nombre es obligatorio.\n";
        } else if (name.length() > 30) {
            errors += "- El nombre no puede pasar de 30 caracteres.\n";
        } else if (Data.categoryNameExists(name, editCategory)) {
            errors += "- Ya existe una categoría con ese nombre.\n";
        }

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Datos incompletos");
            alert.setHeaderText("Revisa los datos de la categoría");
            alert.setContentText(errors);
            alert.showAndWait();
            return false;
        }

        return true;
    }

}