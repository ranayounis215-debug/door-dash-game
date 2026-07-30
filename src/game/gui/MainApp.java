package game.gui;

import javafx.application.Application;
import javafx.stage.Stage;
import game.gui.view.DoorDashStartScreen;
import game.gui.controller.AppState;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        AppState.getInstance();
        DoorDashStartScreen.openOn(stage);
    }

    public static void setScene(javafx.scene.Scene scene) {
        if (primaryStage != null) {
            primaryStage.setScene(scene);
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        Application.launch(MainApp.class, args);
    }
}