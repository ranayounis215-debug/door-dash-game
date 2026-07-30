package game.gui.view;

import game.engine.monsters.Monster;
import game.gui.controller.AppState;
import game.gui.controller.RefreshHub;

import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.media.AudioClip;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;


public class DoorDashEndScreen {

    private static final Map<String, String> MONSTER_IMG = new HashMap<String, String>();
    static {
        MONSTER_IMG.put("james p. sullivan",   "sully.png");
        MONSTER_IMG.put("mike wazowski",       "mike.png");
        MONSTER_IMG.put("randall boggs",       "randall.png");
        MONSTER_IMG.put("celia mae",           "celia.png");
        MONSTER_IMG.put("roz",                 "roz.png");
        MONSTER_IMG.put("fungus",              "fungus.png");
        MONSTER_IMG.put("henry j. waternoose", "waternoose.png");
        MONSTER_IMG.put("yeti",                "yeti.png");
    }

    private DoorDashEndScreen() { }

    public static void show(Stage stage, Monster winner, Monster loser) {
        if (winner == null) return;

        AudioClip winSound = loadSound("/sounds/victory-pop.mp3");

        Pane root = new Pane();
        root.setPrefSize(1200, 800);
        root.setStyle("-fx-background-color: #050505;");

        addDoors(root);
        addConfetti(root);

        Circle burst1 = new Circle(600, 430, 270);
        burst1.setFill(Color.web("#6A1B9A", 0.45));
        Circle burst2 = new Circle(600, 430, 180);
        burst2.setFill(Color.web("#9D4EDD", 0.35));

        Rectangle ribbon = new Rectangle(310, 178, 580, 60);
        ribbon.setArcWidth(20);
        ribbon.setArcHeight(20);
        ribbon.setFill(Color.web("#7B68EE"));

        String roleName = winner.getOriginalRole() != null ? winner.getOriginalRole().name() : "?";
        Text title = text(roleName + " WINS!", 340, 220, 60, "#F94144");
        title.setStroke(Color.WHITE);
        title.setStrokeWidth(3);

        String championLine = "DoorDash Champion: " + winner.getName();
        Text subtitle = text(championLine, 305, 268, 24, "#FFFFFF");

        Pane stats = createStatsPanel(winner, loser);
        stats.setLayoutX(70);
        stats.setLayoutY(330);

        Pane trophy = createTrophy(winner);
        trophy.setLayoutX(455);
        trophy.setLayoutY(310);

        Pane energy = createEnergyPanel(winner);
        energy.setLayoutX(870);
        energy.setLayoutY(330);

        Button playAgain = button("PLAY AGAIN", "#77E047");
        playAgain.setLayoutX(250);
        playAgain.setLayoutY(700);
        playAgain.setOnAction(e -> {
            AppState.getInstance().reset();
            RefreshHub.getInstance().clear();
            DoorDashStartScreen.openOn(stage);
        });

        Button mainMenu = button("MAIN MENU", "#2EC4B6");
        mainMenu.setLayoutX(505);
        mainMenu.setLayoutY(700);
        mainMenu.setOnAction(e -> {
            AppState.getInstance().reset();
            RefreshHub.getInstance().clear();
            DoorDashStartScreen.openOn(stage);
        });

        Button exit = button("EXIT", "#F94144");
        exit.setLayoutX(755);
        exit.setLayoutY(700);
        exit.setOnAction(e -> {
            javafx.application.Platform.exit();
            System.exit(0);
        });

        root.getChildren().addAll(
                burst1, burst2,
                ribbon, title, subtitle,
                stats, trophy, energy,
                playAgain, mainMenu, exit
        );

        animateText(title);
        bounce(trophy);
        playWinSound(winSound);

        Scene scene = new Scene(root, 1200, 800);
        stage.setTitle("DoorDasH - Game Over");
        stage.setResizable(true);
        stage.setScene(scene);
        stage.setWidth(1200);
        stage.setHeight(800);
        stage.centerOnScreen();
        stage.show();
    }



    private static Pane createTrophy(Monster winner) {
        Pane p = new Pane();
        p.setPrefSize(300, 360);

        Ellipse glow = new Ellipse(150, 190, 145, 145);
        glow.setFill(Color.web("#6A1B9A", 0.55));

        Circle body = new Circle(150, 150, 95);
        body.setFill(Color.web("#159A9C"));
        body.setStroke(Color.WHITE);
        body.setStrokeWidth(5);


        String file = MONSTER_IMG.get(winner.getName().trim().toLowerCase());
        try {
            InputStream in = DoorDashEndScreen.class.getResourceAsStream("/images/" + file);
            if (in != null) {
                ImageView iv = new ImageView(new Image(in));
                iv.setFitWidth(160);
                iv.setFitHeight(160);
                iv.setPreserveRatio(true);
                Circle clip = new Circle(80, 80, 80);
                iv.setClip(clip);
                iv.setLayoutX(70);
                iv.setLayoutY(70);
                p.getChildren().addAll(glow, body, iv);
            } else {
                p.getChildren().addAll(glow, body);
            }
        } catch (Exception ignored) {
            p.getChildren().addAll(glow, body);
        }

        Rectangle stand = new Rectangle(95, 250, 110, 70);
        stand.setArcWidth(18);
        stand.setArcHeight(18);
        stand.setFill(Color.web("#7B68EE"));
        stand.setStroke(Color.WHITE);
        stand.setStrokeWidth(4);

        Text one = text("#1", 125, 300, 42, "#FFD93D");

        Ellipse base = new Ellipse(150, 335, 100, 25);
        base.setFill(Color.web("#7B68EE"));
        base.setStroke(Color.WHITE);
        base.setStrokeWidth(4);

        p.getChildren().addAll(stand, one, base);
        return p;
    }

    private static Pane createStatsPanel(Monster winner, Monster loser) {
        Pane p = new Pane();
        Rectangle box = panelBox(300, 330);

        Text title = text("GAME STATS", 40, 55, 30, "#2EC4B6");

        String body =
                "Winner       : " + winner.getName() + "\n" +
                "Role         : " + (winner.getOriginalRole() != null ? winner.getOriginalRole().name() : "?") + "\n" +
                "Final Cell   : " + winner.getPosition() + "\n" +
                "Final Energy : " + winner.getEnergy() + "\n" +
                (loser != null
                    ? "Opponent     : " + loser.getName() + "\n" +
                      "Their Energy : " + loser.getEnergy()
                    : "");
        Text stats = text(body, 20, 105, 17, "#FFFFFF");

        p.getChildren().addAll(box, title, stats);
        return p;
    }

    private static Pane createEnergyPanel(Monster winner) {
        Pane p = new Pane();
        Rectangle box = panelBox(250, 330);

        Text title = text("FINAL ENERGY", 25, 55, 26, "#FFFFFF");

        Rectangle cap1 = new Rectangle(78, 70, 95, 25);
        cap1.setArcWidth(10); cap1.setArcHeight(10);
        cap1.setFill(Color.web("#C99A3B"));

        Rectangle cap2 = new Rectangle(78, 245, 95, 25);
        cap2.setArcWidth(10); cap2.setArcHeight(10);
        cap2.setFill(Color.web("#C99A3B"));

        Rectangle tube = new Rectangle(90, 90, 70, 160);
        tube.setArcWidth(25); tube.setArcHeight(25);
        tube.setFill(Color.TRANSPARENT);
        tube.setStroke(Color.web("#FFD93D"));
        tube.setStrokeWidth(5);

        double ratio = Math.max(0.0, Math.min(1.0, winner.getEnergy() / 1000.0));
        double fluidH = ratio * 150;
        double fluidY = 240 - fluidH;
        Rectangle fluid = new Rectangle(97, fluidY, 56, fluidH);
        fluid.setArcWidth(20); fluid.setArcHeight(20);
        fluid.setFill(Color.web("#77E047"));

        Text number = text(String.valueOf(winner.getEnergy()), 70, 310, 42, "#FFD93D");

        p.getChildren().addAll(box, title, cap1, cap2, fluid, tube, number);
        return p;
    }

    private static Rectangle panelBox(double w, double h) {
        Rectangle box = new Rectangle(w, h);
        box.setFill(Color.web("#050505"));
        box.setStroke(Color.WHITE);
        box.setStrokeWidth(4);
        box.setArcWidth(28); box.setArcHeight(28);
        box.setEffect(new DropShadow(18, Color.web("#FFFFFF", 0.25)));
        return box;
    }

    private static void addDoors(Pane root) {
        String[] colors = {
                "#F94144", "#FF8C00", "#FFD93D",
                "#77E047", "#2EC4B6", "#2D5AA7", "#C2185B"
        };
        for (int i = 0; i < 11; i++) {
            Pane d = door(colors[i % colors.length]);
            d.setLayoutX(35 + i * 105);
            d.setLayoutY(10);
            d.setRotate(-12 + i * 4);
            root.getChildren().add(d);
        }
        for (int i = 0; i < 10; i++) {
            Pane d = door(colors[(i + 2) % colors.length]);
            d.setLayoutX(85 + i * 105);
            d.setLayoutY(715);
            d.setRotate(-10 + i * 3);
            root.getChildren().add(d);
        }
        for (int i = 0; i < 4; i++) {
            Pane left = door(colors[(i + 3) % colors.length]);
            left.setLayoutX(10);
            left.setLayoutY(170 + i * 130);
            left.setRotate(90);
            root.getChildren().add(left);

            Pane right = door(colors[(i + 5) % colors.length]);
            right.setLayoutX(1110);
            right.setLayoutY(170 + i * 130);
            right.setRotate(90);
            root.getChildren().add(right);
        }
    }

    private static Pane door(String color) {
        Pane p = new Pane();
        Rectangle door = new Rectangle(80, 125);
        door.setArcWidth(8); door.setArcHeight(8);
        door.setFill(Color.web(color));
        door.setStroke(Color.WHITE);
        door.setStrokeWidth(4);

        Rectangle panel1 = new Rectangle(16, 20, 48, 35);
        panel1.setFill(Color.TRANSPARENT);
        panel1.setStroke(Color.web("#050505", 0.35));
        panel1.setStrokeWidth(3);

        Rectangle panel2 = new Rectangle(16, 68, 48, 35);
        panel2.setFill(Color.TRANSPARENT);
        panel2.setStroke(Color.web("#050505", 0.35));
        panel2.setStrokeWidth(3);

        Circle knob = new Circle(65, 62, 6);
        knob.setFill(Color.web("#FFD93D"));

        p.getChildren().addAll(door, panel1, panel2, knob);
        return p;
    }

    private static Button button(String label, String color) {
        Button b = new Button(label);
        b.setPrefSize(200, 56);
        b.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 20));
        b.setTextFill(Color.WHITE);
        b.setStyle(
                "-fx-background-color: " + color + ";" +
                "-fx-background-radius: 18;" +
                "-fx-border-color: white;" +
                "-fx-border-width: 4;" +
                "-fx-border-radius: 18;" +
                "-fx-cursor: hand;"
        );
        b.setEffect(new DropShadow(12, Color.web(color)));
        b.setOnMouseEntered(e -> { b.setScaleX(1.06); b.setScaleY(1.06); });
        b.setOnMouseExited(e -> { b.setScaleX(1); b.setScaleY(1); });
        return b;
    }

    private static void addConfetti(Pane root) {
        String[] colors = {
                "#F94144", "#FF8C00", "#FFD93D",
                "#77E047", "#2EC4B6", "#9D4EDD"
        };
        for (int i = 0; i < 35; i++) {
            Rectangle c = new Rectangle(8, 14);
            c.setFill(Color.web(colors[i % colors.length]));
            c.setLayoutX(180 + (i * 27) % 850);
            c.setLayoutY(190 + (i * 43) % 380);
            c.setRotate(i * 17);
            root.getChildren().add(c);
        }
    }

    private static Text text(String value, double x, double y, int size, String color) {
        Text t = new Text(value);
        t.setLayoutX(x);
        t.setLayoutY(y);
        t.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, size));
        t.setFill(Color.web(color));
        return t;
    }

    private static void animateText(Text node) {
        ScaleTransition st = new ScaleTransition(Duration.seconds(0.8), node);
        st.setToX(1.05); st.setToY(1.05);
        st.setAutoReverse(true);
        st.setCycleCount(Animation.INDEFINITE);
        st.play();
    }

    private static void bounce(Pane node) {
        TranslateTransition tt = new TranslateTransition(Duration.seconds(1.1), node);
        tt.setToY(-12);
        tt.setAutoReverse(true);
        tt.setCycleCount(Animation.INDEFINITE);
        tt.play();
    }

    private static AudioClip loadSound(String path) {
        try {
            java.net.URL url = DoorDashEndScreen.class.getResource(path);
            if (url != null) return new AudioClip(url.toExternalForm());
        } catch (Exception ignored) {}
        return null;
    }

    private static void playWinSound(AudioClip clip) {
        if (clip == null) return;
        PauseTransition delay = new PauseTransition(Duration.seconds(0.25));
        delay.setOnFinished(e -> {
            try { clip.setVolume(0.8); clip.play(); } catch (Exception ignored) {}
        });
        delay.play();
    }
}
