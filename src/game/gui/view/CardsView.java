package game.gui.view;

import javafx.animation.RotateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.transform.Rotate;
import javafx.util.Duration;

import java.io.InputStream;

public class CardsView {

    private static final String C_BG     = "#050505";
    private static final String C_BORDER = "#FFFFFF";

    private static final int CARD_W = 46;
    private static final int CARD_H = 70;
    private static final int SLOT_COUNT = 25;

    private final HBox root;
    private final ImageView[] cardViews = new ImageView[SLOT_COUNT];
    private int drawnCount = 0;

    private final Image cardBack;
    private final Image swapImage;
    private final Image energyStealImage;
    private final Image startOverImage;
    private final Image shieldImage;
    private final Image confusionImage;

    public CardsView() {
        cardBack         = loadImage("cardback.png");
        swapImage        = loadImage("swap.png");
        energyStealImage = loadImage("energysteal.png");
        startOverImage   = loadImage("startover.png");
        shieldImage      = loadImage("shield.png");
        confusionImage   = loadImage("confusion.png");

        root = new HBox(3);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setPadding(new Insets(8, 14, 8, 14));
        root.setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;"
        );
        root.setMinHeight(94);
        root.setPrefHeight(100);
        root.setMaxHeight(110);

        for (int i = 0; i < SLOT_COUNT; i++) {
            ImageView iv = new ImageView(cardBack);
            iv.setFitWidth(CARD_W);
            iv.setFitHeight(CARD_H);
            iv.setPreserveRatio(false);
            cardViews[i] = iv;
            root.getChildren().add(iv);
        }
    }

    public void revealNextCard(String cardName) {
        if (drawnCount >= SLOT_COUNT) return;

        int index = drawnCount;
        drawnCount++;

        ImageView iv = cardViews[index];
        Tooltip.install(iv, new Tooltip(cardName == null ? "Card" : cardName));

        RotateTransition firstHalf = new RotateTransition(Duration.millis(220), iv);
        firstHalf.setAxis(Rotate.Y_AXIS);
        firstHalf.setFromAngle(0);
        firstHalf.setToAngle(90);

        firstHalf.setOnFinished(e -> {
            iv.setImage(imageForCard(cardName));
            RotateTransition secondHalf = new RotateTransition(Duration.millis(220), iv);
            secondHalf.setAxis(Rotate.Y_AXIS);
            secondHalf.setFromAngle(-90);
            secondHalf.setToAngle(0);
            secondHalf.play();
        });

        firstHalf.play();
    }

    public void resetCards() {
        drawnCount = 0;
        for (int i = 0; i < SLOT_COUNT; i++) {
            cardViews[i].setImage(cardBack);
        }
    }

    public Node getNode() {
        return root;
    }

    private Image imageForCard(String cardName) {
        if (cardName == null) return cardBack;
        String lower = cardName.toLowerCase();
        if (lower.contains("swap"))                                                  return swapImage   != null ? swapImage : cardBack;
        if (lower.contains("steal") || lower.contains("snatch")
            || lower.contains("thief") || lower.contains("drain"))                  return energyStealImage != null ? energyStealImage : cardBack;
        if (lower.contains("over") || lower.contains("alert")
            || lower.contains("contamin"))                                          return startOverImage   != null ? startOverImage   : cardBack;
        if (lower.contains("shield"))                                               return shieldImage      != null ? shieldImage      : cardBack;
        if (lower.contains("confus") || lower.contains("scramble") || lower.contains("mind")) return confusionImage   != null ? confusionImage   : cardBack;
        return cardBack;
    }

    private Image loadImage(String filename) {
        try {
            InputStream in = getClass().getResourceAsStream("/images/" + filename);
            if (in != null) return new Image(in);
        } catch (Exception e) {
            System.out.println("Could not load card image: " + filename);
        }
        return null;
    }
}
