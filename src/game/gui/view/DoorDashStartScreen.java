package game.gui.view;

import javafx.animation.*;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.util.Random;
import javafx.geometry.Insets;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class DoorDashStartScreen extends Application {

    private String selectedSide = "";

    private AudioClip clickSound;
    private AudioClip selectSound;
    private AudioClip startSound;

    
    public static void openOn(Stage stage) {
        try {
            new DoorDashStartScreen().start(stage);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    @Override
    public void start(Stage stage) {
        loadSounds();

        StackPane root = new StackPane();
        root.setPrefSize(1200, 800);

        Image image = new Image(getClass().getResource("/images/menu-bg.png").toExternalForm());
        ImageView bg = new ImageView(image);
        bg.setFitWidth(1200);
        bg.setFitHeight(800);
        bg.setPreserveRatio(false);

        Pane fogLayer = new Pane();
        fogLayer.setPrefSize(1200, 800);
        addFog(fogLayer);

        Rectangle glow = new Rectangle(650, 150);
        glow.setFill(Color.web("#FFFFFF", 0.08));
        glow.setArcWidth(60);
        glow.setArcHeight(60);
        glow.setTranslateY(-115);
        glow.setEffect(new GaussianBlur(25));

        Button scarer = invisibleButton(350, 100, -175, 108);
        Button laugher = invisibleButton(350, 100, 200, 108);

        Button start = invisibleButton(201, 50, -195, 210);
        Button how = invisibleButton(190, 48, 20, 208);
        Button exit = invisibleButton(175, 48, 230, 208);

        scarer.setOnAction(e -> {
            playSound(selectSound);
            selectedSide = "SCARER";
        });

        laugher.setOnAction(e -> {
            playSound(selectSound);
            selectedSide = "LAUGHER";
        });

        start.setOnAction(e -> {
            playSound(startSound);
            if (selectedSide.equals("")) {
                showPopup("Choose Your Side", "Pick SCARER or LAUGHER first.");
            } else {

                game.engine.Role side = selectedSide.equals("SCARER")
                        ? game.engine.Role.SCARER
                        : game.engine.Role.LAUGHER;
                GameScreen.show(stage, side);
            }
        });

        how.setOnAction(e -> {
            playSound(clickSound);
            showHowToPlay();
        });

        exit.setOnAction(e -> {
            playSound(clickSound);
            stage.close();
        });

        root.getChildren().addAll(bg, fogLayer, glow, scarer, laugher, start, how, exit);

        animateBackground(bg);
        animateGlow(glow);

        Scene scene = new Scene(root, 1200, 800);
        stage.setTitle("DoorDasH");
        stage.setScene(scene);
        stage.show();
    }

    private Button invisibleButton(double w, double h, double x, double y) {
        Button btn = new Button();
        btn.setPrefSize(w, h);
        btn.setTranslateX(x);
        btn.setTranslateY(y);
        btn.setOpacity(0.01);
        btn.setStyle("-fx-background-color: transparent;");

        btn.setOnMouseEntered(e -> {
            btn.setOpacity(0.12);
            btn.setStyle("-fx-background-color: white; -fx-background-radius: 25;");
        });

        btn.setOnMouseExited(e -> {
            btn.setOpacity(0.01);
            btn.setStyle("-fx-background-color: transparent;");
        });

        return btn;
    }

    private void animateBackground(ImageView bg) {
        ScaleTransition zoom = new ScaleTransition(Duration.seconds(4), bg);
        zoom.setFromX(1.0);
        zoom.setFromY(1.0);
        zoom.setToX(1.025);
        zoom.setToY(1.025);
        zoom.setAutoReverse(true);
        zoom.setCycleCount(Animation.INDEFINITE);
        zoom.play();

        TranslateTransition move = new TranslateTransition(Duration.seconds(4), bg);
        move.setFromX(-5);
        move.setToX(5);
        move.setAutoReverse(true);
        move.setCycleCount(Animation.INDEFINITE);
        move.play();
    }

    private void animateGlow(Rectangle glow) {
        FadeTransition pulse = new FadeTransition(Duration.seconds(1.4), glow);
        pulse.setFromValue(0.1);
        pulse.setToValue(0.45);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.play();
    }

    private void addFog(Pane pane) {
        Random r = new Random();

        for (int i = 0; i < 25; i++) {
            Circle fog = new Circle(18 + r.nextInt(45));
            fog.setFill(Color.web("#FFFFFF", 0.05));
            fog.setLayoutX(r.nextInt(1200));
            fog.setLayoutY(r.nextInt(800));
            pane.getChildren().add(fog);

            TranslateTransition move = new TranslateTransition(Duration.seconds(4 + r.nextInt(5)), fog);
            move.setByX(-80 + r.nextInt(160));
            move.setByY(-50 + r.nextInt(100));
            move.setAutoReverse(true);
            move.setCycleCount(Animation.INDEFINITE);
            move.play();
        }
    }

    private void loadSounds() {
        clickSound = loadSound("/sounds/click.wav");
        selectSound = loadSound("/sounds/select.wav");
        startSound = loadSound("/sounds/start.wav");
    }

    private AudioClip loadSound(String path) {
        try {
            return new AudioClip(getClass().getResource(path).toExternalForm());
        } catch (Exception e) {
            return null;
        }
    }

    private void playSound(AudioClip sound) {
        if (sound != null) {
            sound.play();
        }
    }

    private void showHowToPlay() {

        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle("How To Play");
        popup.setResizable(false);

        VBox content = new VBox(22);
        content.setAlignment(Pos.TOP_CENTER);


        content.setPadding(new Insets(30, 40, 30, 40));

        content.setStyle(
                "-fx-background-color: black;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 4;" +
                "-fx-background-radius: 20;" +
                "-fx-border-radius: 20;"
        );

        Label title = new Label("How To Play");
        title.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 42));
        title.setTextFill(Color.web("#FFD93D"));

        Label instructions = new Label(
                "1. Choose your team: SCARER or LAUGHER.\n\n" +
                "2. Press START GAME.\n\n" +
                "3. Roll the dice and move on the board.\n\n" +
                "4. Land on matching Doors to gain energy,\n" +
                "   wrong role = lose energy!\n\n" +
                "5. Use cards and special cells wisely.\n\n" +
                "6. Reach cell 99 with 1000+ energy to win!"
        );

        instructions.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        instructions.setTextFill(Color.WHITE);
        instructions.setWrapText(true);
        instructions.setMaxWidth(720);
        instructions.setAlignment(Pos.CENTER_LEFT);

        Button okButton = new Button("OK");
        okButton.setStyle(
                "-fx-background-color: #66FFF2;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 24px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 25;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 3;" +
                "-fx-border-radius: 25;" +
                "-fx-padding: 10 45 10 45;"
        );

        okButton.setOnAction(e -> popup.close());

        content.getChildren().addAll(title, instructions, okButton);


        Scene scene = new Scene(content, 700, 560);

        popup.setScene(scene);
        popup.showAndWait();
    }
    private void showPopup(String title, String message) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.setTitle(title);

        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);
        box.setStyle(
                "-fx-background-color: #050505;" +
                "-fx-padding: 28;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 3;" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;"
        );

        Label titleLabel = new Label(title);
        titleLabel.setTextFill(Color.web("#FFD93D"));
        titleLabel.setStyle("-fx-font-size: 26px; -fx-font-weight: bold;");

        Label text = new Label(message);
        text.setTextFill(Color.WHITE);
        text.setWrapText(true);
        text.setMaxWidth(430);
        text.setStyle("-fx-font-size: 17px; -fx-font-weight: bold;");

        Button close = new Button("OK");
        close.setPrefWidth(120);
        close.setStyle(
                "-fx-background-color: #2EC4B6;" +
                "-fx-text-fill: white;" +
                "-fx-font-weight: bold;" +
                "-fx-font-size: 15px;" +
                "-fx-background-radius: 15;"
        );
        close.setOnAction(e -> popup.close());

        box.getChildren().addAll(titleLabel, text, close);

        Scene scene = new Scene(box, 500, 360);
        popup.setScene(scene);
        popup.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}