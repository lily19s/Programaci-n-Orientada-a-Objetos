package com.example._controllers;

import java.io.IOException;
import java.util.ArrayList;

import com.example._core.Data;
import com.example._core.Session;
import com.example._enums.Priority;
import com.example._enums.Status;
import com.example._models.Category;
import com.example._models.DashboardTask;
import com.example._models.TeamMember;
import com.example.mainController;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class myTasksController {

    private static final int COLUMNS = 3;

    private static final Priority[] PRIORITY_ORDER = { Priority.HIGH, Priority.MEDIUM, Priority.LOW };

    @FXML
    private ComboBox<String> statusBox, priorityBox, categoryBox, assigneeBox, sortBox;

    @FXML
    private Label totalTasks, resultLabel, emptyLabel, subtitleLabel;

    @FXML
    private VBox assigneeFilterBox;

    @FXML
    private GridPane tasksContainer;

    private boolean updating = false;

    private String textFilter;
    private Status statusFilter;
    private Priority priorityFilter;
    private boolean useCategoryFilter;
    private Category categoryFilter;
    private boolean useAssigneeFilter;
    private TeamMember assigneeFilter;

    @FXML
    private void initialize() {

      
        if (!Session.isAdmin()) {
            assigneeFilterBox.setVisible(false);
            assigneeFilterBox.setManaged(false);
            subtitleLabel.setText("Busca, filtra y ordena tus tareas asignadas");
        }

        assigneeBox.getItems().addAll("Todos", "Sin asignar");
        for (TeamMember member : Data.members) {
            assigneeBox.getItems().add(member.getName());
        }

        statusBox.getItems().add("Todos");
        for (Status status : Status.values()) {
            statusBox.getItems().add(status.toString());
        }

        priorityBox.getItems().addAll("Todas", "Alta", "Media", "Baja");

        categoryBox.getItems().addAll("Todas", "Sin categoría");
        for (Category category : Data.categories) {
            categoryBox.getItems().add(category.getName());
        }

        sortBox.getItems().addAll(
                "Sin ordenar",
                "Prioridad (Alta a Baja)",
                "Fecha límite (más próxima primero)");

        statusBox.getSelectionModel().select(0);
        priorityBox.getSelectionModel().select(0);
        categoryBox.getSelectionModel().select(0);
        assigneeBox.getSelectionModel().select(0);
        sortBox.getSelectionModel().select(0);

       
        mainController.instance.setSearchHandler(this::applyFilters);

        statusBox.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) -> applyFilters());
        priorityBox.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) -> applyFilters());
        categoryBox.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) -> applyFilters());
        assigneeBox.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) -> applyFilters());
        sortBox.getSelectionModel().selectedIndexProperty()
                .addListener((observable, oldIndex, newIndex) -> applyFilters());

        applyFilters();
    }

    private void readFilters() {

        textFilter = mainController.instance.getSearchText();

        int status = statusBox.getSelectionModel().getSelectedIndex();
        statusFilter = (status <= 0) ? null : Status.values()[status - 1];

        int priority = priorityBox.getSelectionModel().getSelectedIndex();
        priorityFilter = (priority <= 0) ? null : PRIORITY_ORDER[priority - 1];

        int category = categoryBox.getSelectionModel().getSelectedIndex();
        useCategoryFilter = category > 0;
        categoryFilter = (category <= 1) ? null : Data.categories.get(category - 2);

        int assignee = assigneeBox.getSelectionModel().getSelectedIndex();
        useAssigneeFilter = assignee > 0;
        assigneeFilter = (assignee <= 1) ? null : Data.members.get(assignee - 2);
    }

    private boolean matches(DashboardTask task) {

        if (!textFilter.isEmpty()) {
            if (task.getTitle() == null || !task.getTitle().toLowerCase().contains(textFilter)) {
                return false;
            }
        }

        if (statusFilter != null && task.getStatus() != statusFilter) {
            return false;
        }

        if (priorityFilter != null && task.getPriority() != priorityFilter) {
            return false;
        }

        if (useCategoryFilter && task.getCategory() != categoryFilter) {
            return false;
        }

        if (useAssigneeFilter && task.getAssignee() != assigneeFilter) {
            return false;
        }

        return true;
    }

    private void sortResults(ArrayList<DashboardTask> list, int mode) {
        for (int i = 0; i < list.size() - 1; i++) {
            for (int j = 0; j < list.size() - 1 - i; j++) {
                if (compare(list.get(j), list.get(j + 1), mode) > 0) {
                    DashboardTask temp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, temp);
                }
            }
        }
    }

    private int compare(DashboardTask a, DashboardTask b, int mode) {

        int byPriority = b.getPriority().ordinal() - a.getPriority().ordinal();
        int byDate = compareDates(a, b);

        if (mode == 1) {
            return byPriority != 0 ? byPriority : byDate;
        }
        return byDate != 0 ? byDate : byPriority;
    }

    private int compareDates(DashboardTask a, DashboardTask b) {
        if (a.getDate() == null && b.getDate() == null) {
            return 0;
        }
        if (a.getDate() == null) {
            return 1;
        }
        if (b.getDate() == null) {
            return -1;
        }
        return a.getDate().compareTo(b.getDate());
    }

    private void applyFilters() {
        if (updating) {
            return;
        }

        readFilters();

        ArrayList<DashboardTask> visible = Session.visibleTasks();

        ArrayList<DashboardTask> results = new ArrayList<>();
        for (DashboardTask task : visible) {
            if (matches(task)) {
                results.add(task);
            }
        }

        int sortMode = sortBox.getSelectionModel().getSelectedIndex();
        if (sortMode > 0) {
            sortResults(results, sortMode);
        }

        tasksContainer.getChildren().clear();

        int position = 0;
        for (DashboardTask task : results) {
            try {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/example/dashboardCard.fxml"));

                VBox card = loader.load();

                dashboardCardContollers controller = loader.getController();
                controller.setTaskInfo(task);
                controller.setOnStatusChanged(this::applyFilters);

                card.setMaxWidth(Double.MAX_VALUE);
                tasksContainer.add(card, position % COLUMNS, position / COLUMNS);
                position++;

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        totalTasks.setText(String.valueOf(results.size()));
        resultLabel.setText("Mostrando " + results.size() + " de " + visible.size() + " tareas");

        boolean empty = results.isEmpty();
        if (visible.isEmpty()) {
            emptyLabel.setText(Session.isAdmin() ? "Aún no hay tareas registradas." : "Aún no tienes tareas asignadas.");
        } else {
            emptyLabel.setText("No se encontraron tareas con los criterios seleccionados.");
        }
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);
    }

    @FXML
    private void clearFilters() {
        updating = true;

        mainController.instance.clearSearch();
        statusBox.getSelectionModel().select(0);
        priorityBox.getSelectionModel().select(0);
        categoryBox.getSelectionModel().select(0);
        assigneeBox.getSelectionModel().select(0);
        sortBox.getSelectionModel().select(0);

        updating = false;
        applyFilters();
    }
}