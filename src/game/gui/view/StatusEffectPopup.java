package game.gui.view;


import javafx.animation.*;
import javafx.geometry.*;
import javafx.scene.control.Label;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import javafx.scene.paint.*;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.*;
import javafx.util.Duration;
import game.gui.view.MonsterUIConfig;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class StatusEffectPopup extends StackPane {

    
    private static final Map<String, String[]> INFO = new HashMap<String, String[]>() {{
        
        put("shield",   new String[]{
            "SHIELD",        "#1d4ed8", "#93c5fd",
            "No energy loss from traps or enemy effects."
        });
        put("frozen",   new String[]{
            "FROZEN",        "#0c4a6e", "#38bdf8",
            "Skip your entire next turn."
        });
        put("momentum", new String[]{
            "MOMENTUM RUSH", "#78350f", "#fbbf24",
            "Move at 3x speed for the next 3 turns."
        });
        put("focus",    new String[]{
            "FOCUS MODE",    "#4a044e", "#d8b4fe",
            "Move at normal speed (not halved) for the next 2 turns."
        });
        put("confused", new String[]{
            "CONFUSED",      "#7c2d12", "#fb923c",
            "Your role is swapped with the opponent for the effect's duration."
        });
    }};

   
    private final HBox      banner;
    private final Label     effectName;
    private final Label     monsterLine;
    private final Label     nextLabel;
    private final Label     descLabel;
    private final Label     turnsLabel;
    private final ImageView effectImage;

    private Timeline autoHide;
    private boolean  showing = false;


    public StatusEffectPopup() {
        setVisible(false);
        setMouseTransparent(false);
        setAlignment(Pos.CENTER);


        Rectangle scrim = new Rectangle();
        scrim.setFill(Color.web("#000000", 0.70));
        scrim.widthProperty().bind(widthProperty());
        scrim.heightProperty().bind(heightProperty());
        scrim.setOnMouseClicked(e -> hide());


        VBox card = new VBox(0);
        card.setMaxWidth(360);
        card.setMaxHeight(380);
        card.setStyle(
            "-fx-background-color: #111111;" +
            "-fx-border-color: #374151;" +
            "-fx-border-width: 3px;" +
            "-fx-border-radius: 14px;" +
            "-fx-background-radius: 14px;"
        );
        card.setEffect(new javafx.scene.effect.DropShadow(30, Color.BLACK));
        card.setOnMouseClicked(e -> {});


        banner = new HBox();
        banner.setAlignment(Pos.CENTER);
        banner.setMinHeight(42);
        banner.setStyle(
            "-fx-background-color: #1d4ed8;" +
            "-fx-background-radius: 12px 12px 0 0;"
        );
        effectName = new Label("SHIELD");
        effectName.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 20));
        effectName.setTextFill(Color.WHITE);
        banner.getChildren().add(effectName);


        monsterLine = new Label("Mike is affected!");
        monsterLine.setFont(Font.font("Nunito", FontWeight.BOLD, 12));
        monsterLine.setTextFill(Color.web("#94a3b8"));
        monsterLine.setPadding(new Insets(6, 16, 0, 16));


        effectImage = new ImageView();
        effectImage.setFitWidth(200);
        effectImage.setFitHeight(140);
        effectImage.setPreserveRatio(true);
        effectImage.setSmooth(true);
        StackPane imgHolder = new StackPane(effectImage);
        imgHolder.setPadding(new Insets(10, 14, 4, 14));


        VBox desc = new VBox(4);
        desc.setPadding(new Insets(8, 20, 14, 20));
        desc.setStyle(
            "-fx-background-color: #1e2030;" +
            "-fx-background-radius: 0 0 12px 12px;"
        );

        nextLabel = new Label("EFFECT:");
        nextLabel.setFont(Font.font("Nunito", FontWeight.EXTRA_BOLD, 10));
        nextLabel.setTextFill(Color.web("#fbbf24"));

        descLabel = new Label("Effect description here.");
        descLabel.setFont(Font.font("Nunito", FontWeight.BOLD, 13));
        descLabel.setTextFill(Color.web("#e2e8f0"));
        descLabel.setWrapText(true);

        turnsLabel = new Label("Duration: — turns");
        turnsLabel.setFont(Font.font("Nunito", FontWeight.BOLD, 11));
        turnsLabel.setTextFill(Color.web("#fbbf24"));

        Label hint = new Label("Click anywhere to dismiss early");
        hint.setFont(Font.font("Nunito", 9));
        hint.setTextFill(Color.web("#4b5563"));
        hint.setPadding(new Insets(4, 0, 0, 0));

        desc.getChildren().addAll(nextLabel, descLabel, turnsLabel, hint);
        card.getChildren().addAll(banner, monsterLine, imgHolder, desc);

        getChildren().addAll(scrim, card);


        scrim.setUserData(card);
    }





    
    public void show(MonsterUIConfig config, String effect, int turns) {
        if (autoHide != null) autoHide.stop();

        String[] info = INFO.getOrDefault(effect, new String[]{
            effect.toUpperCase(), "#374151", "#9ca3af", "Effect applied."
        });


        banner.setStyle(
            "-fx-background-color: " + info[1] + ";" +
            "-fx-background-radius: 12px 12px 0 0;"
        );


        effectName.setText(info[0]);
        nextLabel.setTextFill(Color.web(info[2]));

        String durationText = turns > 0
            ? "Duration: " + turns + " turn" + (turns == 1 ? "" : "s")
            : "Duration: Until triggered";
        turnsLabel.setText(durationText);
        turnsLabel.setTextFill(Color.web(info[2]));

        monsterLine.setText(config.monsterName + " — " + info[0].toLowerCase());

        descLabel.setText(info[3]);


        String path = config.effectPath(effect);
        try {
            InputStream is = getClass().getResourceAsStream(path);
            if (is != null) {
                effectImage.setImage(new Image(is));
            } else {
                effectImage.setImage(null);
                System.err.println("StatusEffectPopup: resource not found: " + path);
            }
        } catch (Exception ex) {
            effectImage.setImage(null);
            System.err.println("StatusEffectPopup: failed to load " + path + ": " + ex.getMessage());
        }


        VBox card = (VBox) getChildren().get(1);
        setVisible(true);
        setOpacity(0);
        card.setScaleX(0.82); card.setScaleY(0.82);

        ParallelTransition in = new ParallelTransition(
            fadeTransition(this, 0, 1, 180),
            scaleTransition(card, 0.82, 1.0, 220)
        );
        in.play();
        showing = true;


        double durationMs = config.popupDurationSeconds(turns) * 1000;
        autoHide = new Timeline(
            new KeyFrame(Duration.millis(durationMs), e -> hide())
        );
        autoHide.play();
    }

    
    public void hide() {
        if (!showing || !isVisible()) return;
        if (autoHide != null) autoHide.stop();
        showing = false;

        VBox card = (VBox) getChildren().get(1);
        ParallelTransition out = new ParallelTransition(
            fadeTransition(this, 1, 0, 180),
            scaleTransition(card, 1.0, 0.88, 180)
        );
        out.setOnFinished(e -> setVisible(false));
        out.play();
    }





    private FadeTransition fadeTransition(javafx.scene.Node n,
                                          double from, double to, int ms) {
        FadeTransition ft = new FadeTransition(Duration.millis(ms), n);
        ft.setFromValue(from); ft.setToValue(to);
        return ft;
    }

    private ScaleTransition scaleTransition(javafx.scene.Node n,
                                             double from, double to, int ms) {
        ScaleTransition st = new ScaleTransition(Duration.millis(ms), n);
        st.setFromX(from); st.setFromY(from);
        st.setToX(to);     st.setToY(to);
        return st;
    }
}
