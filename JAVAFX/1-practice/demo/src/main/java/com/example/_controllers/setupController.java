package com.example._controllers;

import com.example.App;
import com.example._core.Data;
import com.example._core.Session;
import com.example._enums.Role;
import com.example._models.User;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;


public class setupController {

    @FXML
    private TextField nameField, emailField, usernameField;
    @FXML
    private PasswordField passwordField, confirmField;
    @FXML
    private Label errorLabel;

    @FXML
    private void initialize() {
        Platform.runLater(() -> nameField.requestFocus());
    }

    @FXML
    private void create() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        String confirm = confirmField.getText() == null ? "" : confirmField.getText();

        String error = null;
        if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            error = "Completa todos los campos.";
        } else if (name.length() > 60) {
            error = "El nombre no puede pasar de 60 caracteres.";
        } else if (!email.contains("@") || !email.contains(".") || email.contains(" ")) {
            error = "El correo electrónico no es válido.";
        } else if (username.length() < 3 || username.length() > 20 || username.contains(" ")) {
            error = "El usuario debe tener de 3 a 20 caracteres, sin espacios.";
        } else if (password.length() < 6) {
            error = "La contraseña debe tener al menos 6 caracteres.";
        } else if (!password.equals(confirm)) {
            error = "Las contraseñas no coinciden.";
        }

        if (error != null) {
            errorLabel.setText(error);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            return;
        }

        User principal = new User(name, email, username, password, Role.ADMIN);
        principal.setPrincipal(true);
        Data.addUser(principal);

        Session.login(username, password);
        App.showMain();
    }
}