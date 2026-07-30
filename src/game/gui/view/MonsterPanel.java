package game.gui.view;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.InputStream;

public class MonsterPanel extends VBox {

    private static final String C_BG       = "#050505";
    private static final String C_BORDER   = "#FFFFFF";
    private static final String C_GOLD     = "#FFD93D";
    private static final String C_TEAL     = "#2EC4B6";
    private static final String C_PURPLE   = "#7B68EE";
    private static final String C_RED      = "#F94144";
    private static final String C_GREEN    = "#77E047";
    private static final String C_ORANGE   = "#FF8C00";
    private static final String C_BLUE     = "#2D5AA7";
    private static final String C_PANEL    = "#0a0a14";

    private static final String[] NAME_COLORS = {
        C_GOLD, C_TEAL, C_PURPLE, C_GREEN, C_ORANGE, C_RED, C_BLUE
    };

    private final boolean isPlayer;
    private final MonsterUIConfig config;
    private final String originalRole;
    private final StatusEffectPopup popup;

    private final Label currentRoleLabel;
    private final HBox  currentRoleRow;
    private final Label positionLabel;
    private final Label cellTypeLabel;
    private final Label turnNumberLabel;


    private final Rectangle canisterFluid;
    private final Label energyNumberLabel;
    private static final double CAN_FLUID_X      = 30;
    private static final double CAN_FLUID_MAX_H  = 130;
    private static final double CAN_FLUID_BASE_Y = 30 + CAN_FLUID_MAX_H;


    private final StackPane chipShield, chipFrozen, chipMomentum, chipFocus, chipConfused;
    private final ImageView icnShield, icnFrozen, icnMomentum, icnFocus, icnConfused;
    private final Label     cntShield, cntFrozen, cntMomentum, cntFocus, cntConfused;

    private boolean prevShield;
    private int prevFrozen, prevMomentum, prevFocus, prevConfused;

    public MonsterPanel(boolean isPlayer, MonsterUIConfig config,
                        String originalRole, StatusEffectPopup popup) {
        this.isPlayer     = isPlayer;
        this.config       = config;
        this.originalRole = originalRole;
        this.popup        = popup;

        String teamColor = isPlayer ? C_GREEN : C_RED;

        setMinWidth(300); setMaxWidth(300); setPrefWidth(300);
        setSpacing(0);
        setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;"
        );


        VBox headerSection = new VBox(4);
        headerSection.setAlignment(Pos.CENTER);
        headerSection.setPadding(new Insets(10, 8, 6, 8));
        headerSection.setStyle(
            "-fx-background-color:" + C_PANEL + ";" +
            "-fx-background-radius:11 11 0 0;"
        );

        StackPane portraitCircle = buildCirclePortrait(120, teamColor);

        HBox nameRow = buildColoredName(config.monsterName);
        nameRow.setAlignment(Pos.CENTER);

        Label badge = new Label(isPlayer ? "PLAYER" : "OPPONENT");
        badge.setTextFill(Color.WHITE);
        badge.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        badge.setStyle(
            "-fx-background-color:" + teamColor + ";" +
            "-fx-background-radius:10;" +
            "-fx-padding:3 12 3 12;"
        );

        headerSection.getChildren().addAll(portraitCircle, nameRow, badge);
        getChildren().add(headerSection);


        VBox info = new VBox(4);
        info.setPadding(new Insets(8, 10, 6, 10));
        info.setStyle("-fx-background-color:" + C_BG + ";");

        info.getChildren().add(infoRow("TYPE", config.displayType, C_PURPLE));
        info.getChildren().add(infoRow("ORIG. ROLE", originalRole, C_BLUE));

        currentRoleRow = new HBox(8);
        currentRoleRow.setAlignment(Pos.CENTER_LEFT);
        currentRoleRow.setPadding(new Insets(4, 10, 4, 10));
        applyRowStyle(currentRoleRow, C_ORANGE);
        Label currLabel = new Label("CURR. ROLE");
        currLabel.setTextFill(Color.web(C_ORANGE));
        currLabel.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        currLabel.setMinWidth(95);
        currentRoleLabel = new Label(originalRole);
        currentRoleLabel.setTextFill(Color.WHITE);
        currentRoleLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 13));
        currentRoleRow.getChildren().addAll(currLabel, currentRoleLabel);
        info.getChildren().add(currentRoleRow);

        getChildren().add(info);


        VBox posSection = new VBox(4);
        posSection.setPadding(new Insets(2, 10, 6, 10));
        posSection.setStyle("-fx-background-color:" + C_BG + ";");

        HBox posTurnRow = new HBox(6);
        posTurnRow.setAlignment(Pos.CENTER);

        VBox posCol = new VBox(1); posCol.setAlignment(Pos.CENTER); posCol.setMinWidth(78);
        Label posHeader = new Label("POSITION");
        posHeader.setTextFill(Color.web(C_TEAL));
        posHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        positionLabel = new Label("Cell 0");
        positionLabel.setTextFill(Color.WHITE);
        positionLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 17));
        posCol.getChildren().addAll(posHeader, positionLabel);

        VBox cellCol = new VBox(1); cellCol.setAlignment(Pos.CENTER);
        HBox.setHgrow(cellCol, Priority.ALWAYS);
        Label cellHeader = new Label("ON CELL");
        cellHeader.setTextFill(Color.web(C_GOLD));
        cellHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        cellTypeLabel = new Label("Normal");
        cellTypeLabel.setTextFill(Color.WHITE);
        cellTypeLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 12));
        cellTypeLabel.setWrapText(true);
        cellTypeLabel.setAlignment(Pos.CENTER);
        cellTypeLabel.setMaxWidth(100);
        cellCol.getChildren().addAll(cellHeader, cellTypeLabel);

        VBox turnCol = new VBox(1); turnCol.setAlignment(Pos.CENTER); turnCol.setMinWidth(56);
        Label turnHeader = new Label("TURN");
        turnHeader.setTextFill(Color.web(C_PURPLE));
        turnHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        turnNumberLabel = new Label("1");
        turnNumberLabel.setTextFill(Color.WHITE);
        turnNumberLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 17));
        turnCol.getChildren().addAll(turnHeader, turnNumberLabel);

        posTurnRow.getChildren().addAll(posCol, cellCol, turnCol);

        StackPane framed = new StackPane(posTurnRow);
        framed.setPadding(new Insets(6, 4, 6, 4));
        framed.setStyle(
            "-fx-background-color:" + C_PANEL + ";" +
            "-fx-background-radius:8;" +
            "-fx-border-color:" + C_TEAL + ";" +
            "-fx-border-width:2;" +
            "-fx-border-radius:8;"
        );
        posSection.getChildren().add(framed);
        getChildren().add(posSection);


        VBox statusSection = new VBox(6);
        statusSection.setPadding(new Insets(4, 10, 6, 10));
        statusSection.setStyle("-fx-background-color:" + C_BG + ";");

        Label statusHeader = new Label("STATUS EFFECTS");
        statusHeader.setTextFill(Color.web(C_TEAL));
        statusHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 10));

        icnShield   = effectIcon("shield");
        icnFrozen   = effectIcon("frozen");
        icnMomentum = effectIcon("momentum");
        icnFocus    = effectIcon("focus");
        icnConfused = effectIcon("confused");

        cntShield   = countLabel("off");
        cntFrozen   = countLabel("off");
        cntMomentum = countLabel("off");
        cntFocus    = countLabel("off");
        cntConfused = countLabel("off");

        chipShield   = buildChip("SHIELD",   C_BLUE,   icnShield,   cntShield);
        chipFrozen   = buildChip("FROZEN",   C_TEAL,   icnFrozen,   cntFrozen);
        chipMomentum = buildChip("MOMENT",   C_ORANGE, icnMomentum, cntMomentum);
        chipFocus    = buildChip("FOCUS",    C_PURPLE, icnFocus,    cntFocus);
        chipConfused = buildChip("CONFUSE",  C_RED,    icnConfused, cntConfused);

        chipShield.setOpacity(0.3); chipFrozen.setOpacity(0.3);
        chipMomentum.setOpacity(0.3); chipFocus.setOpacity(0.3);
        chipConfused.setOpacity(0.3);

        HBox row1 = new HBox(6, chipShield, chipFrozen, chipMomentum);
        row1.setAlignment(Pos.CENTER);
        HBox row2 = new HBox(6, chipFocus, chipConfused);
        row2.setAlignment(Pos.CENTER);

        statusSection.getChildren().addAll(statusHeader, row1, row2);
        getChildren().add(statusSection);


        VBox canisterSection = new VBox(6);
        canisterSection.setAlignment(Pos.CENTER);
        canisterSection.setPadding(new Insets(8, 10, 14, 10));
        canisterSection.setStyle(
            "-fx-background-color:" + C_PANEL + ";" +
            "-fx-background-radius:0 0 11 11;"
        );

        VBox.setVgrow(canisterSection, Priority.ALWAYS);

        Label energyHeader = new Label("ENERGY CANISTER");
        energyHeader.setTextFill(Color.web(C_GOLD));
        energyHeader.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 11));

        Pane canister = buildEnergyCanister();
        canisterFluid     = (Rectangle) canister.getProperties().get("fluid");
        energyNumberLabel = (Label) canister.getProperties().get("number");

        StackPane canisterCenter = new StackPane(canister);
        canisterCenter.setAlignment(Pos.CENTER);
        canisterCenter.setMinWidth(0);
        canisterCenter.setPrefWidth(280);

        canisterSection.getChildren().addAll(energyHeader, canisterCenter);
        getChildren().add(canisterSection);
    }

    private StackPane buildCirclePortrait(double size, String rim) {
        StackPane wrap = new StackPane();
        wrap.setMinSize(size, size); wrap.setMaxSize(size, size);
        wrap.setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-background-radius:" + (size/2) + ";" +
            "-fx-border-color:" + rim + ";" +
            "-fx-border-width:4;" +
            "-fx-border-radius:" + (size/2) + ";"
        );
        ImageView iv = loadPortrait();
        if (iv.getImage() != null) {
            double d = size - 14;
            iv.setFitWidth(d); iv.setFitHeight(d);
            iv.setPreserveRatio(true);
            Circle clip = new Circle(d/2, d/2, d/2);
            iv.setClip(clip);
            wrap.getChildren().add(iv);
        }
        return wrap;
    }

    private HBox buildColoredName(String name) {
        HBox row = new HBox(1);
        row.setAlignment(Pos.CENTER);
        int idx = 0;
        for (char c : name.toCharArray()) {
            Label l = new Label(String.valueOf(c));
            l.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 18));
            l.setTextFill(Color.web(NAME_COLORS[idx % NAME_COLORS.length]));
            if (c != ' ') idx++;
            row.getChildren().add(l);
        }
        return row;
    }

    private Pane buildEnergyCanister() {
        Pane p = new Pane();
        p.setMinSize(220, 180); p.setMaxSize(220, 180);


        Rectangle base = new Rectangle(18, 162, 110, 18);
        base.setArcWidth(10); base.setArcHeight(10);
        base.setFill(Color.web("#C99A3B"));


        Rectangle tube = new Rectangle(28, 28, 90, 134);
        tube.setArcWidth(24); tube.setArcHeight(24);
        tube.setFill(Color.TRANSPARENT);
        tube.setStroke(Color.web(C_GOLD));
        tube.setStrokeWidth(4);


        Rectangle fluid = new Rectangle(CAN_FLUID_X, CAN_FLUID_BASE_Y, 86, 0);
        fluid.setArcWidth(20); fluid.setArcHeight(20);
        fluid.setFill(Color.web(C_GREEN));


        Line target = new Line(28, 32, 118, 32);
        target.setStroke(Color.web(C_RED));
        target.setStrokeWidth(1.5);
        target.getStrokeDashArray().addAll(4.0, 3.0);


        Rectangle cap = new Rectangle(20, 14, 106, 14);
        cap.setArcWidth(8); cap.setArcHeight(8);
        cap.setFill(Color.web("#C99A3B"));
        Rectangle capTop = new Rectangle(30, 6, 86, 12);
        capTop.setArcWidth(6); capTop.setArcHeight(6);
        capTop.setFill(Color.web(C_GOLD));
        capTop.setStroke(Color.web("#8a6000"));
        capTop.setStrokeWidth(1.5);


        Label number = new Label("0");
        number.setTextFill(Color.WHITE);
        number.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 22));
        number.setStyle(
            "-fx-background-color: rgba(0,0,0,0.75);" +
            "-fx-background-radius:5;" +
            "-fx-padding:3 12 3 12;"
        );
        number.setLayoutX(38); number.setLayoutY(82);


        Label hi = new Label("1000 WIN");
        hi.setTextFill(Color.web(C_GOLD));
        hi.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        hi.setLayoutX(125); hi.setLayoutY(28);

        Label lo = new Label("0");
        lo.setTextFill(Color.web("#888"));
        lo.setFont(Font.font("Arial", FontWeight.BOLD, 9));
        lo.setLayoutX(130); lo.setLayoutY(155);

        p.getChildren().addAll(base, fluid, tube, target, cap, capTop, number, hi, lo);
        p.getProperties().put("fluid", fluid);
        p.getProperties().put("number", number);
        return p;
    }

    private HBox infoRow(String labelText, String value, String accentColor) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(4, 10, 4, 10));
        applyRowStyle(row, accentColor);
        Label l = new Label(labelText);
        l.setTextFill(Color.web(accentColor));
        l.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        l.setMinWidth(95);
        Label v = new Label(value);
        v.setTextFill(Color.WHITE);
        v.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 13));
        row.getChildren().addAll(l, v);
        return row;
    }

    private void applyRowStyle(HBox row, String accent) {
        row.setStyle(
            "-fx-background-color:" + C_PANEL + ";" +
            "-fx-background-radius:6;" +
            "-fx-border-color:" + accent + ";" +
            "-fx-border-width:0 0 0 4;" +
            "-fx-border-radius:6;"
        );
    }

    private Label countLabel(String init) {
        Label l = new Label(init);
        l.setTextFill(Color.WHITE);
        l.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        return l;
    }

    private ImageView effectIcon(String effect) {
        ImageView iv = new ImageView();
        iv.setFitWidth(54); iv.setFitHeight(54);
        iv.setPreserveRatio(true); iv.setSmooth(true);
        try {
            InputStream in = getClass().getResourceAsStream(config.effectPath(effect));
            if (in != null) iv.setImage(new Image(in));
        } catch (Exception ignored) {}
        return iv;
    }

    private StackPane buildChip(String name, String accent, ImageView icon, Label countLbl) {
        StackPane chip = new StackPane();
        chip.setMinSize(78, 96); chip.setMaxSize(78, 96);
        chip.setStyle(
            "-fx-background-color:" + C_BG + ";" +
            "-fx-background-radius:8;" +
            "-fx-border-color:" + accent + ";" +
            "-fx-border-width:2;" +
            "-fx-border-radius:8;"
        );

        VBox stack = new VBox(2);
        stack.setAlignment(Pos.CENTER);
        stack.setPadding(new Insets(4));
        stack.getChildren().add(icon);
        Label nameL = new Label(name);
        nameL.setTextFill(Color.web(accent));
        nameL.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 9));
        stack.getChildren().add(nameL);
        stack.getChildren().add(countLbl);

        chip.getChildren().add(stack);
        return chip;
    }

    private ImageView loadPortrait() {
        try {
            InputStream in = getClass().getResourceAsStream("/images/" + config.imageKey + ".png");
            if (in != null) return new ImageView(new Image(in));
        } catch (Exception ignored) {}
        try {
            String fallback = config.monsterName.toLowerCase().split(" ")[0] + ".png";
            InputStream in = getClass().getResourceAsStream("/images/" + fallback);
            if (in != null) return new ImageView(new Image(in));
        } catch (Exception ignored) {}
        return new ImageView();
    }

    public void update(String currRole, int energy,
                       int position, String cellType,
                       boolean hasShield,
                       int frozenTurns, int momentumTurns,
                       int focusTurns,  int confusedTurns,
                       int turnNumber,  int monsterTurnsLeft) {

        boolean confused = currRole != null && !currRole.equals(originalRole);
        currentRoleLabel.setText(currRole == null ? "-" : (confused ? currRole + " !" : currRole));
        currentRoleLabel.setTextFill(confused ? Color.web(C_RED) : Color.WHITE);
        applyRowStyle(currentRoleRow, confused ? C_RED : C_ORANGE);

        energyNumberLabel.setText(String.valueOf(energy));
        double ratio = Math.max(0.0, Math.min(1.0, energy / 1000.0));
        double h = ratio * CAN_FLUID_MAX_H;
        canisterFluid.setHeight(h);
        canisterFluid.setY(CAN_FLUID_BASE_Y - h);
        String fluidColor = (ratio >= 0.6) ? C_GREEN : (ratio >= 0.3) ? C_ORANGE : C_RED;
        canisterFluid.setFill(Color.web(fluidColor));

        positionLabel.setText("Cell " + position);
        cellTypeLabel.setText(cellType == null ? "Normal" : cellType);

        turnNumberLabel.setText(String.valueOf(turnNumber));

        applyChip(chipShield,   cntShield,   hasShield,            0,             "ON",  "off");
        applyChip(chipFrozen,   cntFrozen,   frozenTurns   > 0,    frozenTurns,   null,  "off");
        applyChip(chipMomentum, cntMomentum, momentumTurns > 0,    momentumTurns, null,  "off");
        applyChip(chipFocus,    cntFocus,    focusTurns    > 0,    focusTurns,    null,  "off");
        applyChip(chipConfused, cntConfused, confusedTurns > 0,    confusedTurns, null,  "off");

        if (popup != null) {
            if (!prevShield && hasShield)                 popup.show(config, "shield",   1);
            if (prevFrozen   <= 0 && frozenTurns   > 0)   popup.show(config, "frozen",   frozenTurns);
            if (prevMomentum <= 0 && momentumTurns > 0)   popup.show(config, "momentum", momentumTurns);
            if (prevFocus    <= 0 && focusTurns    > 0)   popup.show(config, "focus",    focusTurns);
            if (prevConfused <= 0 && confusedTurns > 0)   popup.show(config, "confused", confusedTurns);
        }

        prevShield   = hasShield;
        prevFrozen   = frozenTurns;
        prevMomentum = momentumTurns;
        prevFocus    = focusTurns;
        prevConfused = confusedTurns;
    }

    private void applyChip(StackPane chip, Label countLbl,
                           boolean active, int turns,
                           String onText, String offText) {
        chip.setOpacity(active ? 1.0 : 0.3);
        if (active) {
            if (turns > 0) {
                countLbl.setText(turns + (turns == 1 ? " turn" : " turns"));
            } else if (onText != null) {
                countLbl.setText(onText);
            }
        } else {
            countLbl.setText(offText);
        }
    }

    public void flashEnergyLoss() {
        Color orig = (Color) canisterFluid.getFill();
        canisterFluid.setFill(Color.web("#ff1744"));
        PauseTransition p = new PauseTransition(Duration.millis(350));
        p.setOnFinished(e -> canisterFluid.setFill(orig));
        p.play();
    }

    public void flashShieldBlock() {
        if (chipShield.getOpacity() < 0.5) return;
        FadeTransition ft = new FadeTransition(Duration.millis(200), chipShield);
        ft.setFromValue(1.0); ft.setToValue(0.3);
        ft.setCycleCount(4); ft.setAutoReverse(true);
        ft.play();
    }

    public void showFreezeSkip() {
        Rectangle tint = new Rectangle(300, 1000, Color.web(C_TEAL, 0.18));
        getChildren().add(tint);
        PauseTransition p = new PauseTransition(Duration.millis(800));
        p.setOnFinished(e -> getChildren().remove(tint));
        p.play();
    }
}
