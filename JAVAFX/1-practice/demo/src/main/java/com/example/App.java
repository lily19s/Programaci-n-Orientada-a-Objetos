package com.example;

import java.io.IOException;

import com.example._core.Data;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException {

        stage = primaryStage;
        stage.setTitle("TaskFlow");

        String firstView = Data.needsSetup() ? "/com/example/setup.fxml" : "/com/example/login.fxml";
        stage.setScene(new Scene(loadFXML(firstView)));
        stage.setMaximized(true);
        stage.show();
    }

    public static void showLogin() {
        setRoot("/com/example/login.fxml");
    }

    public static void showMain() {
        setRoot("/com/example/primary.fxml");
    }

    private static void setRoot(String resourcePath) {
        try {
            stage.getScene().setRoot(loadFXML(resourcePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static Parent loadFXML(String resourcePath) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(resourcePath));
        return fxmlLoader.load();
    }

    @Override
    public void stop() {
        Data.save();
    }

    public static void main(String[] args) {

        Data.load();

        launch();
    }

}