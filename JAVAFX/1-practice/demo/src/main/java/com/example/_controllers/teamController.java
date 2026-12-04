package com.example._controllers;

import java.io.IOException;

import com.example._core.Data;
import com.example._core.Session;
import com.example._models.TeamMember;
import com.example._models.User;
import com.example.mainController;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class teamController {

    @FXML
    private FlowPane membersContainer;

    @FXML
    private Label totalMembers, emptyLabel;

    @FXML
    private TextField searchField;

    @FXML
    private Button accountButton;

    @FXML
    private void initialize() {

        
        User me = Session.getCurrentUser();
        boolean principal = me != null && me.isPrincipal();
        accountButton.setVisible(principal);
        accountButton.setManaged(principal);
       
        searchField.textProperty().addListener((observable, oldText, newText) -> buildCards());

        buildCards();
    }

    private void buildCards() {

        membersContainer.getChildren().clear();

        String search = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        int shown = 0;

        for (TeamMember member : Data.members) {

            
            if (!search.isEmpty() && !member.getEmail().toLowerCase().contains(search)) {
                continue;
            }

            try {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/com/example/memberCard.fxml")
                );

                VBox card = loader.load();

                memberCardController controller = loader.getController();
                controller.setMember(member);

                membersContainer.getChildren().add(card);
                shown++;

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        totalMembers.setText(String.valueOf(shown));

       
        boolean empty = (shown == 0);
        if (Data.members.isEmpty()) {
            emptyLabel.setText("Aún no hay miembros registrados.");
        } else {
            emptyLabel.setText("No se encontró ningún miembro con ese correo.");
        }
        emptyLabel.setVisible(empty);
        emptyLabel.setManaged(empty);
    }

    
    @FXML
    private void editMyAccount() {
        User me = Session.getCurrentUser();
        if (me == null || !me.isPrincipal()) {
            return;
        }

        TextField nameField = new TextField(me.getName());
        TextField emailField = new TextField(me.getEmail());
        TextField usernameField = new TextField(me.getUsername());
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Déjala vacía para no cambiarla");
        PasswordField confirmField = new PasswordField();
        PasswordField currentField = new PasswordField();
        currentField.setPromptText("Obligatoria para guardar");
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #dc2626;");
        errorLabel.setWrapText(true);

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.addRow(0, new Label("Nombre"), nameField);
        form.addRow(1, new Label("Correo"), emailField);
        form.addRow(2, new Label("Usuario"), usernameField);
        form.addRow(3, new Label("Nueva contraseña"), newPasswordField);
        form.addRow(4, new Label("Confirmar nueva"), confirmField);
        form.addRow(5, new Label("Contraseña actual"), currentField);
        form.add(errorLabel, 0, 6, 2, 1);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Mi cuenta");
        dialog.setHeaderText("Editar la cuenta del administrador principal");
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String newPassword = newPasswordField.getText();

            String error = null;
            if (name.isEmpty() || email.isEmpty() || username.isEmpty()) {
                error = "Nombre, correo y usuario son obligatorios.";
            } else if (!email.contains("@") || !email.contains(".") || email.contains(" ")) {
                error = "El correo electrónico no es válido.";
            } else if (username.length() < 3 || username.length() > 20 || username.contains(" ")) {
                error = "El usuario debe tener de 3 a 20 caracteres, sin espacios.";
            } else if (!username.equalsIgnoreCase(me.getUsername()) && Data.usernameExists(username)) {
                error = "Ya existe un usuario con ese nombre de acceso.";
            } else if (!newPassword.isEmpty() && newPassword.length() < 6) {
                error = "La nueva contraseña debe tener al menos 6 caracteres.";
            } else if (!newPassword.equals(confirmField.getText())) {
                error = "La confirmación de la nueva contraseña no coincide.";
            } else if (!me.checkPassword(currentField.getText())) {
                error = "La contraseña actual es incorrecta.";
            }

            if (error != null) {
                errorLabel.setText(error);
                event.consume(); 
                return;
            }

            me.setName(name);
            me.setEmail(email);
            me.setUsername(username);
            if (!newPassword.isEmpty()) {
                me.changePassword(newPassword);
            }
            Data.save();
            mainController.instance.refreshUser();
        });

        dialog.showAndWait();
    }

    @FXML
    private void showNewMember() {
        mainController.instance.showNewMember();
    }
}