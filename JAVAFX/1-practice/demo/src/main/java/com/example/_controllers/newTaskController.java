package com.example._controllers;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

import com.example._core.Data;
import com.example._core.Session;
import com.example._enums.Priority;
import com.example._enums.Status;
import com.example._models.Category;
import com.example._models.DashboardTask;
import com.example._models.TeamMember;
import com.example.mainController;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class newTaskController {

    @FXML
    private Label formTitle;
    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionField;
    @FXML
    private ComboBox<String> priorityBox;
    @FXML
    private DatePicker datePicker;
    @FXML
    private Button deleteButton;

   @FXML
    private ComboBox<Status> statusBox;

    @FXML
    private ComboBox<String> assigneeBox;

    @FXML
    private ComboBox<String> categoryBox;
  

    private DashboardTask editTask;


    @FXML
    private void initialize() {
        priorityBox.getItems().addAll("Alta", "Media", "Baja");
        priorityBox.setValue("Media");
        datePicker.setValue(LocalDate.now());

        statusBox.getItems().addAll(Status.values());
        statusBox.setValue(Status.TODO);

        if (Session.isAdmin()) {
            assigneeBox.getItems().add("Sin asignar");
            for (TeamMember member : Data.members) {
                assigneeBox.getItems().add(member.toString());
            }
        } else {
            TeamMember me = Session.getCurrentMember();
            assigneeBox.getItems().add(me == null ? "Sin asignar" : me.toString());
            assigneeBox.setDisable(true);
        }
        assigneeBox.getSelectionModel().select(0);

        
        categoryBox.getItems().add("Sin categoría");
        for (Category category : Data.categories) {
            categoryBox.getItems().add(category.getName());
        }
        categoryBox.getSelectionModel().select(0);

        deleteButton.setVisible(false);
        deleteButton.setManaged(false);
       
    }

    public void setTask(DashboardTask task) {
        this.editTask = task;

        formTitle.setText("Editar tarea");
        titleField.setText(task.getTitle());
        descriptionField.setText(task.getDescription());

        switch (task.getPriority()) {
            case HIGH:
                priorityBox.setValue("Alta");
                break;
            case MEDIUM:
                priorityBox.setValue("Media");
                break;
            default:
                priorityBox.setValue("Baja");
                break;
        }

        LocalDate localDate = task.getDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        datePicker.setValue(localDate);

        statusBox.setValue(task.getStatus());

        if (Session.isAdmin()) {
            assigneeBox.getSelectionModel().select(Data.members.indexOf(task.getAssignee()) + 1);
        }

        
        categoryBox.getSelectionModel().select(Data.categories.indexOf(task.getCategory()) + 1);

        deleteButton.setVisible(true);
        deleteButton.setManaged(true);

       
    }

    @FXML
    private void save() {
        if (!validate()) {
            return;
        }

        String title = titleField.getText();
        String description = descriptionField.getText();

        Priority priority;
        switch (priorityBox.getValue()) {
            case "Alta":
                priority = Priority.HIGH;
                break;
            case "Media":
                priority = Priority.MEDIUM;
                break;
            default:
                priority = Priority.LOW;
                break;
        }

        Date date = Date.from(datePicker.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());

        Status status = statusBox.getValue();

        TeamMember assignee;
        if (Session.isAdmin()) {
            int position = assigneeBox.getSelectionModel().getSelectedIndex();
            assignee = (position <= 0) ? null : Data.members.get(position - 1);
        } else {
            assignee = (editTask == null) ? Session.getCurrentMember() : editTask.getAssignee();
        }

        int categoryPosition = categoryBox.getSelectionModel().getSelectedIndex();
        Category category = (categoryPosition <= 0) ? null : Data.categories.get(categoryPosition - 1);

        if (editTask == null) {

            DashboardTask newTask = new DashboardTask(title, description, date, 0, 0, priority, status);
            newTask.setAssignee(assignee);
            newTask.setCategory(category);
            Data.addTask(newTask);

        } 
        else {
            editTask.setTitle(title);
            editTask.setDescription(description);
            editTask.setPriority(priority);
            editTask.setDate(date);
            editTask.setStatus(status);
            editTask.setAssignee(assignee);
            editTask.setCategory(category);
            Data.save();
        }

        goBack();
    }

    @FXML
    private void cancel() {
        goBack();
    }

    @FXML
    private void delete() {
        if (editTask == null) {
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar tarea");
        confirm.setHeaderText("¿Estás seguro de eliminar esta tarea?");
        confirm.setContentText(editTask.getTitle());

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Data.removeTask(editTask);
            goBack();
        }
    }

    private boolean validate() {
        String errors = "";

        String title = titleField.getText() == null ? "" : titleField.getText().trim();
        String description = descriptionField.getText() == null ? "" : descriptionField.getText().trim();

        if (title.isEmpty()) {
            errors += "- El título es obligatorio.\n";
        } else if (title.length() > 60) {
            errors += "- El título no puede pasar de 60 caracteres.\n";
        }

        if (description.isEmpty()) {
            errors += "- La descripción es obligatoria.\n";
        } else if (description.length() > 200) {
            errors += "- La descripción no puede pasar de 200 caracteres.\n";
        }

        if (priorityBox.getValue() == null) {
            errors += "- Selecciona una prioridad.\n";
        }

        if (datePicker.getValue() == null) {
            errors += "- La fecha límite es obligatoria.\n";
        } else if (editTask == null && datePicker.getValue().isBefore(LocalDate.now())) {
            errors += "- La fecha límite no puede ser anterior a hoy.\n";
        }

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Datos incompletos");
            alert.setHeaderText("Revisa los datos de la tarea");
            alert.setContentText(errors);
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private void goBack() {
        mainController.instance.showPreviousView();
    }
}