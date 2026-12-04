package com.example;

import java.io.IOException;

import com.example._controllers.newMemberController;
import com.example._controllers.newTaskController;
import com.example._core.Session;
import com.example._models.DashboardTask;
import com.example._models.TeamMember;
import com.example._models.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

public class mainController {

    public static mainController instance;

    private static final String DASHBOARD_VIEW = "/com/example/Dashboard.fxml";

    private String currentView = DASHBOARD_VIEW;
    private String returnView = DASHBOARD_VIEW;

    @FXML
    private StackPane mainContainer;

    @FXML
    private TextField searchField;

    @FXML
    private Label userInitials, userName, userRole;

    @FXML
    private HBox teamMenu, settingsMenu;

    private Runnable searchHandler;

    @FXML
    private void initialize() {
        instance = this;

        applySession();

        searchField.textProperty().addListener((observable, oldText, newText) -> {
            if (searchHandler != null) {
                searchHandler.run();
            }
        });

        laodView("/com/example/Dashboard.fxml");
    }

    
    private void applySession() {
        refreshUser();

        boolean admin = Session.isAdmin();
        teamMenu.setVisible(admin);
        teamMenu.setManaged(admin);
        settingsMenu.setVisible(admin);
        settingsMenu.setManaged(admin);
    }

    
    public void refreshUser() {
        User user = Session.getCurrentUser();
        if (user != null) {
            userInitials.setText(user.getInitials());
            userName.setText(user.getName());
            userRole.setText(user.getRole().toString());
        }
    }

    private boolean isAdminView(String view) {
        return view.endsWith("/Team.fxml")
                || view.endsWith("/Settings.fxml")
                || view.endsWith("/userTeam.fxml");
    }

    @FXML
    private void logout() {
        Session.logout();
        App.showLogin();
    }

    @FXML
    public void showMyTasks() {
        laodView("/com/example/MyTasks.fxml");
    }

    @FXML
    void showCalendar() {
        laodView("/com/example/Calendar.fxml");
    }

    @FXML
    void showSettings() {
        laodView("/com/example/Settings.fxml");
    }

    @FXML
    public void showTeam() {
        laodView("/com/example/Team.fxml");
    }

    @FXML
    public void showDashboard() {
        laodView("/com/example/Dashboard.fxml");
    }

    @FXML
    void showNewTask() {
        laodView("/com/example/newTask.fxml");
    }

    public void showEditTask(DashboardTask task) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/newTask.fxml"));

            Parent view = loader.load();

            newTaskController controller = loader.getController();
            controller.setTask(task);
            returnView = currentView;

            useSearch(false);
            mainContainer.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showNewMember() {
        laodView("/com/example/userTeam.fxml");
    }

    public void showEditMember(TeamMember member) {

        if (!Session.isAdmin()) {
            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/userTeam.fxml"));

            Parent view = loader.load();

            newMemberController controller = loader.getController();
            controller.setMember(member);
            returnView = currentView;

            useSearch(false);
            mainContainer.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void showPreviousView() {
        laodView(returnView);
    }

    public String getSearchText() {
        String text = searchField.getText();
        return text == null ? "" : text.trim().toLowerCase();
    }

    public void setSearchHandler(Runnable handler) {
        this.searchHandler = handler;
    }

    public void clearSearch() {
        searchField.clear();
    }

    private void useSearch(boolean visible) {
        if (!visible) {
            searchHandler = null;
            searchField.clear();
        }
        searchField.setVisible(visible);
        searchField.setManaged(visible);
    }

    private void laodView(String taskView) {

        
        if (isAdminView(taskView) && !Session.isAdmin()) {
            taskView = DASHBOARD_VIEW;
        }

        try {

            boolean isForm = taskView.endsWith("/newTask.fxml") || taskView.endsWith("/userTeam.fxml");
            if (isForm) {
                returnView = currentView;
            } else {
                currentView = taskView;
            }

            boolean searchable = taskView.endsWith("/Dashboard.fxml") || taskView.endsWith("/MyTasks.fxml");

            searchHandler = null;
            if (!searchable) {
                searchField.clear();
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(taskView));

            Parent view = loader.load();

            searchField.setVisible(searchable);
            searchField.setManaged(searchable);

            mainContainer.getChildren().setAll(view);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}