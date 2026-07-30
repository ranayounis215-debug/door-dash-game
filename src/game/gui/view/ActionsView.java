package game.gui.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ActionsView {

    private static final String C_BG     = "#050505";
    private static final String C_PANEL  = "#0a0a14";
    private static final String C_BORDER = "#FFFFFF";
    private static final String C_GOLD   = "#FFD93D";
    private static final String C_TEAL   = "#2EC4B6";
    private static final String C_PURPLE = "#7B68EE";
    private static final String C_GREEN  = "#77E047";

    private final VBox root;
    private final Label turnLabel;
    private final Label currentPlayerLabel;
    private final Label eventLabel;
    private final Label diceNumberLabel;
    private final Label diceMovedLabel;
    private final Button rollButton;
    private final Button powerupButton;
    private boolean powerupUsedThisTurn = false;

    public ActionsView() {

        turnLabel = new Label("Waiting for game to start");
        turnLabel.setTextFill(Color.web(C_GOLD));
        turnLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 18));

        currentPlayerLabel = new Label("");
        currentPlayerLabel.setTextFill(Color.WHITE);
        currentPlayerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        currentPlayerLabel.setWrapText(true);

        VBox infoBox = new VBox(2, turnLabel, currentPlayerLabel);
        HBox.setHgrow(infoBox, Priority.ALWAYS);


        Label diceHeader = new Label("LAST ROLL");
        diceHeader.setTextFill(Color.web(C_GOLD));
        diceHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 10));

        diceNumberLabel = new Label("-");
        diceNumberLabel.setTextFill(Color.web(C_GOLD));
        diceNumberLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 38));
        diceNumberLabel.setStyle("-fx-effect: dropshadow(gaussian, " + C_GOLD + ", 12, 0.5, 0, 0);");

        diceMovedLabel = new Label("");
        diceMovedLabel.setTextFill(Color.web(C_TEAL));
        diceMovedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));

        VBox diceBox = new VBox(0, diceHeader, diceNumberLabel, diceMovedLabel);
        diceBox.setAlignment(Pos.CENTER);
        diceBox.setMinWidth(110);
        diceBox.setPrefWidth(110);
        diceBox.setStyle(
            "-fx-background-color:" + C_PANEL + ";" +
            "-fx-background-radius:10;" +
            "-fx-border-color:" + C_GOLD + ";" +
            "-fx-border-width:2;" +
            "-fx-border-radius:10;" +
            "-fx-padding:4 8 4 8;"
        );

        HBox topRow = new HBox(14, infoBox, diceBox);
        topRow.setAlignment(Pos.CENTER_LEFT);


        rollButton    = makeButton("ROLL DICE", C_GREEN);
        powerupButton = makeButton("ACTIVATE POWERUP", C_PURPLE);
        rollButton.setDisable(true);
        powerupButton.setDisable(true);

        eventLabel = new Label("");
        eventLabel.setTextFill(Color.web(C_TEAL));
        eventLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 13));
        eventLabel.setWrapText(true);

        HBox btnRow = new HBox(12);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        btnRow.getChildren().addAll(rollButton, powerupButton, eventLabel);
        HBox.setHgrow(eventLabel, Priority.ALWAYS);

        root = new VBox(8, topRow, btnRow);
        root.setPadding(new Insets(14, 16, 10, 16));
        root.setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;"
        );
        root.setMinHeight(140);
        root.setPrefHeight(146);
        root.setMaxHeight(160);
    }

    private Button makeButton(String text, String accent) {
        Button b = new Button(text);
        b.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 13));
        b.setTextFill(Color.WHITE);
        b.setStyle(
            "-fx-background-color:" + accent + ";" +
            "-fx-background-radius:10;" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:2;" +
            "-fx-border-radius:10;" +
            "-fx-padding:6 18 6 18;" +
            "-fx-cursor:hand;"
        );
        b.setOnMouseEntered(e -> b.setStyle(
            "-fx-background-color:" + accent + ";" +
            "-fx-background-radius:10;" +
            "-fx-border-color:" + C_GOLD + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:10;" +
            "-fx-padding:5 17 5 17;" +
            "-fx-cursor:hand;"
        ));
        b.setOnMouseExited(e -> b.setStyle(
            "-fx-background-color:" + accent + ";" +
            "-fx-background-radius:10;" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:2;" +
            "-fx-border-radius:10;" +
            "-fx-padding:6 18 6 18;" +
            "-fx-cursor:hand;"
        ));
        return b;
    }

    public void setOnRollDice(Runnable handler) {
        rollButton.setOnAction(e -> handler.run());
    }

    public void setOnActivatePowerup(Runnable handler) {
        powerupButton.setOnAction(e -> {
            handler.run();
            powerupUsedThisTurn = true;
            powerupButton.setDisable(true);
            powerupButton.setText("POWERUP USED");
        });
    }

    public void setTurnInfo(String turnInfo) {
        turnLabel.setText(turnInfo == null ? "" : turnInfo);
    }

    public void setCurrentPlayerInfo(String playerInfo) {
        currentPlayerLabel.setText(playerInfo == null ? "" : playerInfo);
    }

    
    public void setDiceResult(int roll) {
        diceNumberLabel.setText(String.valueOf(roll));
        diceMovedLabel.setText("");
    }

    
    public void setDiceResult(int roll, int cellsMoved) {
        diceNumberLabel.setText(String.valueOf(roll));
        if (cellsMoved > 0 && cellsMoved != roll) {
            diceMovedLabel.setText("(moved " + cellsMoved + ")");
        } else {
            diceMovedLabel.setText("");
        }
    }

    public void clearDiceResult() {
        diceNumberLabel.setText("-");
        diceMovedLabel.setText("");
    }

    public void setEventMessage(String message) {
        eventLabel.setText(message == null ? "" : message);
    }

    public void clearEventMessage() {
        eventLabel.setText("");
    }

    public void setRollEnabled(boolean enabled) {
        rollButton.setDisable(!enabled);
    }

    public void setPowerupEnabled(boolean enabled) {
        if (!powerupUsedThisTurn) {
            powerupButton.setDisable(!enabled);
        }
    }

    public void resetPowerupForNewTurn() {
        powerupUsedThisTurn = false;
        powerupButton.setText("ACTIVATE POWERUP");
    }

    public Node getNode() {
        return root;
    }
}
