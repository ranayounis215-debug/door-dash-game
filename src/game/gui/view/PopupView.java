package game.gui.view;

import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;

public class PopupView {

    private static final String C_BG     = "#050505";
    private static final String C_GOLD   = "#FFD93D";
    private static final String C_RED    = "#F94144";
    private static final String C_TEAL   = "#2EC4B6";
    private static final String C_PURPLE = "#7B68EE";
    private static final String C_GREEN  = "#77E047";
    private static final String C_ORANGE = "#FF8C00";
    private static final String C_BLUE   = "#2D5AA7";


    public static void showCardDrawn(String cardName) {
        showCardDrawn(cardName, null);
    }

    public static void showCardDrawn(String cardName, String description) {
        VBox box = baseBox(C_GOLD);
        box.getChildren().add(title("CARD DRAWN", C_GOLD));

        Image cardImg = loadCardImage(cardName);
        if (cardImg != null) {
            ImageView iv = new ImageView(cardImg);
            iv.setFitWidth(340); iv.setFitHeight(460);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        }

        Label nameL = body(cardName == null ? "Card" : cardName, C_GOLD, 22);
        box.getChildren().add(nameL);
        if (description != null && !description.isEmpty()) {
            box.getChildren().add(body(description, "#FFFFFF", 15));
        }
        box.getChildren().add(closeButton(C_GOLD));
        show("Card Drawn", box);
    }


    public static void showDiceRoll(String monsterName, int roll, int cellsMoved, boolean teleported) {
        VBox box = baseBox(C_GOLD);
        box.getChildren().add(title("DICE ROLL", C_GOLD));


        Label rollLabel = new Label(String.valueOf(roll));
        rollLabel.setTextFill(Color.web(C_GOLD));
        rollLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 96));
        rollLabel.setStyle("-fx-effect: dropshadow(gaussian, " + C_GOLD + ", 18, 0.5, 0, 0);");
        box.getChildren().add(rollLabel);

        Label who = body(monsterName + " rolled a " + roll, "#FFFFFF", 16);
        box.getChildren().add(who);

        if (teleported) {
            box.getChildren().add(body("Cell effect will move the monster", C_TEAL, 13));
        } else {
            String moveText = "Moving " + cellsMoved + " cell" + (cellsMoved == 1 ? "" : "s");
            box.getChildren().add(body(moveText, C_GREEN, 14));
        }

        Button ok = closeButton(C_GOLD);
        box.getChildren().add(ok);


        showAutoClose("Dice Roll", box, ok, 1800);
    }


    public static void showDoorLanded(String monsterName, String roleMatched,
                                     int doorEnergy, int energyDelta, boolean shielded) {
        String accent = roleMatched.equalsIgnoreCase("SCARER") ? C_PURPLE : C_TEAL;
        VBox box = baseBox(accent);

        box.getChildren().add(title("DOOR OPENED", accent));


        Image door = loadByName(roleMatched.equalsIgnoreCase("SCARER")
                              ? "door_scarer.png" : "door_laugher.png");
        if (door != null) {
            ImageView iv = new ImageView(door);
            iv.setFitWidth(180); iv.setFitHeight(240);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        }

        box.getChildren().add(body(roleMatched + " DOOR", accent, 22));
        box.getChildren().add(body("Energy value: " + doorEnergy, C_GOLD, 18));

        String result;
        String resultColor;
        if (shielded) {
            result = monsterName + "'s shield blocked the energy loss!";
            resultColor = C_BLUE;
        } else if (energyDelta > 0) {
            result = "Role matched! Team gained " + energyDelta + " energy.";
            resultColor = C_GREEN;
        } else if (energyDelta < 0) {
            result = "Role mismatch! Team lost " + (-energyDelta) + " energy.";
            resultColor = C_RED;
        } else {
            result = "Door has already been used.";
            resultColor = "#888888";
        }
        box.getChildren().add(body(result, resultColor, 14));

        box.getChildren().add(closeButton(accent));
        show("Door", box);
    }


    public static void showMonsterCellLanded(String landingName, String landingRole,
                                              String cellMonsterName, String cellMonsterRole,
                                              boolean sameRole) {
        VBox box = baseBox(C_BLUE);

        box.getChildren().add(title("MONSTER CELL", C_BLUE));


        Image portrait = loadByName(monsterPortrait(cellMonsterName));
        if (portrait != null) {
            ImageView iv = new ImageView(portrait);
            double d = 160;
            iv.setFitWidth(d); iv.setFitHeight(d);
            iv.setPreserveRatio(true);
            Circle clip = new Circle(d/2, d/2, d/2);
            iv.setClip(clip);
            box.getChildren().add(iv);
        }

        box.getChildren().add(body(cellMonsterName, C_GOLD, 20));
        box.getChildren().add(body("Role: " + cellMonsterRole, "#FFFFFF", 14));

        String result, resultColor;
        if (sameRole) {
            result = "Same role! " + landingName + "'s powerup activates for FREE.";
            resultColor = C_GREEN;
        } else {
            result = "Different role encounter - check the energy canisters for any changes.";
            resultColor = C_ORANGE;
        }
        box.getChildren().add(body(result, resultColor, 14));

        box.getChildren().add(closeButton(C_BLUE));
        show("Monster Cell", box);
    }


    public static void showConveyorLanded(int effect) {
        VBox box = baseBox(C_GREEN);
        box.getChildren().add(title("CONVEYOR BELT", C_GREEN));

        Image img = loadByName("conveyorbelt.png");
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(220); iv.setFitHeight(180);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        }

        box.getChildren().add(body("Moved forward " + effect + " cells", C_GREEN, 20));
        box.getChildren().add(body("Zoom!", "#FFFFFF", 12));
        box.getChildren().add(closeButton(C_GREEN));
        show("Conveyor Belt", box);
    }


    public static void showSockLanded(int effect, boolean shielded) {
        VBox box = baseBox(C_ORANGE);
        box.getChildren().add(title("CONTAMINATION SOCK", C_ORANGE));

        Image img = loadByName("sock.png");
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(220); iv.setFitHeight(180);
            iv.setPreserveRatio(true);
            box.getChildren().add(iv);
        }

        box.getChildren().add(body("Fell back " + Math.abs(effect) + " cells!", C_ORANGE, 20));
        if (shielded) {
            box.getChildren().add(body("Shield blocked the 100 energy loss.", C_BLUE, 14));
        } else {
            box.getChildren().add(body("-100 energy", C_RED, 14));
        }
        box.getChildren().add(closeButton(C_ORANGE));
        show("Contamination Sock", box);
    }


    public static void showError(String reason) {
        VBox box = baseBox(C_RED);
        box.getChildren().add(title("INVALID ACTION", C_RED));
        box.getChildren().add(body(reason == null ? "Action could not be performed." : reason,
                                   "#FFFFFF", 15));
        box.getChildren().add(body("The game continues. Please choose another action.",
                                   "#888888", 12));
        box.getChildren().add(closeButton(C_RED));
        show("Invalid Action", box);
    }

    public static void showFrozen(String monsterName) {
        VBox box = baseBox(C_TEAL);
        box.getChildren().add(title("TURN SKIPPED", C_TEAL));
        box.getChildren().add(body((monsterName == null ? "Monster" : monsterName) + " is frozen.",
                                   "#FFFFFF", 18));
        box.getChildren().add(body("Their turn has been skipped.", "#FFFFFF", 14));
        box.getChildren().add(closeButton(C_TEAL));
        show("Turn Skipped", box);
    }

    public static void showShieldBlocked(String monsterName, int damageBlocked) {
        VBox box = baseBox(C_GREEN);
        box.getChildren().add(title("SHIELD ACTIVATED", C_GREEN));
        box.getChildren().add(body((monsterName == null ? "Monster" : monsterName)
                                + "'s shield blocked the hit.", "#FFFFFF", 16));
        if (damageBlocked > 0) {
            box.getChildren().add(body("Absorbed " + damageBlocked + " energy.", "#FFFFFF", 13));
        }
        box.getChildren().add(closeButton(C_GREEN));
        show("Shield Activated", box);
    }

    public static void showInfo(String titleText, String message) {
        VBox box = baseBox(C_GOLD);
        box.getChildren().add(title(titleText == null ? "INFO" : titleText, C_GOLD));
        if (message != null) box.getChildren().add(body(message, "#FFFFFF", 14));
        box.getChildren().add(closeButton(C_GOLD));
        show(titleText == null ? "Info" : titleText, box);
    }


    private static VBox baseBox(String accent) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(22, 28, 20, 28));
        box.setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-border-color:" + accent + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;"
        );
        return box;
    }

    private static Label title(String text, String color) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 22));
        return l;
    }

    private static Label body(String text, String color, int size) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Arial", size <= 12 ? FontWeight.BOLD : FontWeight.EXTRA_BOLD, size));
        l.setWrapText(true);
        l.setMaxWidth(430);
        l.setAlignment(Pos.CENTER);
        l.setStyle("-fx-text-alignment: center;");
        return l;
    }

    private static Button closeButton(String accent) {
        Button b = new Button("OK");
        b.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 14));
        b.setTextFill(Color.WHITE);
        b.setStyle(
            "-fx-background-color:" + accent + ";" +
            "-fx-background-radius:10;" +
            "-fx-border-color:#FFFFFF;" +
            "-fx-border-width:2;" +
            "-fx-border-radius:10;" +
            "-fx-padding:6 36 6 36;" +
            "-fx-cursor:hand;"
        );
        return b;
    }

    private static void show(String windowTitle, VBox content) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(windowTitle);
        dialog.setResizable(false);

        Button closeBtn = (Button) content.getChildren().get(content.getChildren().size() - 1);
        closeBtn.setOnAction(e -> dialog.close());

        Scene scene = new Scene(content);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    
    private static void showAutoClose(String windowTitle, VBox content, Button ok, int millis) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(windowTitle);
        dialog.setResizable(false);

        ok.setOnAction(e -> dialog.close());

        Scene scene = new Scene(content);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);

        PauseTransition autoClose = new PauseTransition(Duration.millis(millis));
        autoClose.setOnFinished(e -> { if (dialog.isShowing()) dialog.close(); });
        autoClose.play();

        dialog.showAndWait();
    }


    private static String monsterPortrait(String monsterName) {
        if (monsterName == null) return "cardback.png";
        String key = monsterName.trim().toLowerCase();
        if (key.contains("sullivan") || key.startsWith("sully"))   return "sully.png";
        if (key.contains("mike"))                                  return "mike.png";
        if (key.contains("randall"))                               return "randall.png";
        if (key.contains("celia"))                                 return "celia.png";
        if (key.contains("roz"))                                   return "roz.png";
        if (key.contains("fungus"))                                return "fungus.png";
        if (key.contains("waternoose"))                            return "waternoose.png";
        if (key.contains("yeti"))                                  return "yeti.png";
        return "cardback.png";
    }

    private static Image loadCardImage(String cardName) {
        if (cardName == null) return loadByName("cardback.png");
        String lower = cardName.toLowerCase();
        String file;
        if (lower.contains("swap"))                                file = "swap.png";
        else if (lower.contains("steal") || lower.contains("snatch")
              || lower.contains("thief") || lower.contains("drain")) file = "energysteal.png";
        else if (lower.contains("over") || lower.contains("alert")
              || lower.contains("contamin"))                       file = "startover.png";
        else if (lower.contains("shield"))                         file = "shield.png";
        else if (lower.contains("confus") || lower.contains("scramble")
              || lower.contains("mind"))                           file = "confusion.png";
        else                                                       file = "cardback.png";
        return loadByName(file);
    }

    private static Image loadByName(String filename) {
        try {
            InputStream in = PopupView.class.getResourceAsStream("/images/" + filename);
            if (in != null) return new Image(in);
        } catch (Exception ignored) {}
        return null;
    }
}
