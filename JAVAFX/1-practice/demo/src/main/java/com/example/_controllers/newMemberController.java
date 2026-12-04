package com.example._controllers;

import java.util.Optional;

import com.example._core.Data;
import com.example._core.Session;
import com.example._enums.Role;
import com.example._models.TeamMember;
import com.example._models.User;
import com.example.mainController;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class newMemberController {

    @FXML
    private Label formTitle;
    @FXML
    private TextField nameField, emailField;
    @FXML
    private ComboBox<String> roleBox;
    @FXML
    private Button deleteButton;

   
    @FXML
    private CheckBox accessCheck;
    @FXML
    private VBox accessFields;
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField, confirmField;
    @FXML
    private ComboBox<Role> accessRoleBox;
    @FXML
    private Label accessHint, accessInfo;

   
    private TeamMember editMember;

    @FXML
    private void initialize() {
        roleBox.getItems().addAll("Líder de proyecto", "Desarrollador", "Diseñador", "QA / Pruebas", "Analista");

        deleteButton.setVisible(false);
        deleteButton.setManaged(false);

        
        accessFields.visibleProperty().bind(accessCheck.selectedProperty());
        accessFields.managedProperty().bind(accessCheck.selectedProperty());

        accessRoleBox.getItems().add(Role.USER);
        if (Data.canCreateAdmin()) {
            accessRoleBox.getItems().add(Role.ADMIN);
            accessHint.setText("Para crear otro administrador se pedirá la contraseña del administrador principal.");
        } else {
            accessHint.setText("Ya existen " + Data.MAX_ADMINS
                    + " administradores (el máximo): solo se pueden crear usuarios normales.");
        }
        accessRoleBox.setValue(Role.USER);

        accessInfo.setVisible(false);
        accessInfo.setManaged(false);
    }

    public void setMember(TeamMember member) {
        this.editMember = member;

        formTitle.setText("Editar miembro");
        nameField.setText(member.getName());
        emailField.setText(member.getEmail());
        roleBox.setValue(member.getRole());

        deleteButton.setVisible(true);
        deleteButton.setManaged(true);

        
        if (member.hasAccess()) {
            accessCheck.setSelected(false);
            accessCheck.setVisible(false);
            accessCheck.setManaged(false);
            accessInfo.setText("Tiene acceso como \"" + member.getUser().getUsername()
                    + "\" (" + member.getUser().getRole() + ").");
            accessInfo.setVisible(true);
            accessInfo.setManaged(true);
        }
    }

    @FXML
    private void save() {
        if (!validate()) {
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String role = roleBox.getValue();

        
        User newUser = null;
        if (accessCheck.isSelected()) {
            Role accessRole = accessRoleBox.getValue();
            if (accessRole == Role.ADMIN && !confirmPrincipal()) {
                return;
            }
            newUser = new User(name, email, usernameField.getText().trim(), passwordField.getText(), accessRole);
        }

        if (editMember == null) {
            TeamMember member = new TeamMember(role, name, email);
            if (newUser != null) {
                Data.addUser(newUser);
                member.setUser(newUser);
            }
            Data.addMember(member);
        } else {
            
            editMember.setName(name);
            editMember.setEmail(email);
            editMember.setRole(role);
            if (editMember.hasAccess()) {
                editMember.getUser().setName(name);
                editMember.getUser().setEmail(email);
            }
            if (newUser != null) {
                Data.addUser(newUser);
                editMember.setUser(newUser);
            }
            Data.save();
        }

        goBack();
    }

    
    private boolean confirmPrincipal() {
        PasswordField field = new PasswordField();
        field.setPromptText("Contraseña del administrador principal");

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Autorización requerida");
        dialog.setHeaderText("Para crear otro administrador ingresa la contraseña del administrador principal.");
        dialog.getDialogPane().setContent(field);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialog.setResultConverter(button -> button == ButtonType.OK ? field.getText() : null);

        Optional<String> result = dialog.showAndWait();
        if (!result.isPresent()) {
            return false;
        }

        if (Session.verifyPrincipal(result.get())) {
            return true;
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Autorización denegada");
        alert.setHeaderText("Contraseña incorrecta");
        alert.setContentText("No se creó el administrador.");
        alert.showAndWait();
        return false;
    }

    @FXML
    private void cancel() {
        goBack();
    }

    @FXML
    private void delete() {
        if (editMember == null) {
            return;
        }

        if (editMember.getUser() != null && editMember.getUser() == Session.getCurrentUser()) {
            Alert own = new Alert(Alert.AlertType.WARNING);
            own.setTitle("Eliminar miembro");
            own.setHeaderText("No puedes eliminar tu propia cuenta");
            own.showAndWait();
            return;
        }

        int total = Data.countTasksOf(editMember);

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Eliminar miembro");
        confirm.setHeaderText("¿Estás seguro de eliminar a este miembro?");
        confirm.setContentText(editMember.getName() + " tiene " + total
                + " tarea(s) asignada(s). Las tareas se conservarán sin responsable."
                + (editMember.hasAccess() ? " También se eliminará su acceso a la aplicación." : ""));

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Data.removeMember(editMember);
            goBack();
        }
    }

    private boolean validate() {
        String errors = "";

        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        String email = emailField.getText() == null ? "" : emailField.getText().trim();

        if (name.isEmpty()) {
            errors += "- El nombre es obligatorio.\n";
        } else if (name.length() > 60) {
            errors += "- El nombre no puede pasar de 60 caracteres.\n";
        }

        if (email.isEmpty()) {
            errors += "- El correo electrónico es obligatorio.\n";
        } else if (!email.contains("@") || !email.contains(".") || email.contains(" ")) {
            errors += "- El correo electrónico no es válido.\n";
        } else if (Data.emailExists(email, editMember)) {
            errors += "- Ya existe un miembro con ese correo.\n";
        }

        if (roleBox.getValue() == null) {
            errors += "- Selecciona un rol.\n";
        }

        if (accessCheck.isSelected()) {
            String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
            String password = passwordField.getText() == null ? "" : passwordField.getText();
            String confirm = confirmField.getText() == null ? "" : confirmField.getText();

            if (username.length() < 3 || username.length() > 20 || username.contains(" ")) {
                errors += "- El usuario debe tener de 3 a 20 caracteres, sin espacios.\n";
            } else if (Data.usernameExists(username)) {
                errors += "- Ya existe un usuario con ese nombre de acceso.\n";
            }
            if (password.length() < 6) {
                errors += "- La contraseña debe tener al menos 6 caracteres.\n";
            } else if (!password.equals(confirm)) {
                errors += "- Las contraseñas no coinciden.\n";
            }
            if (accessRoleBox.getValue() == Role.ADMIN && !Data.canCreateAdmin()) {
                errors += "- Ya existe el máximo de administradores.\n";
            }
        }

        if (!errors.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Datos incompletos");
            alert.setHeaderText("Revisa los datos del miembro");
            alert.setContentText(errors);
            alert.showAndWait();
            return false;
        }

        return true;
    }

    private void goBack() {
        mainController.instance.showTeam();
    }
}