package game.gui.view;

import game.engine.Constants;
import game.engine.Role;
import game.engine.cells.*;
import game.engine.monsters.Monster;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameBoardView {

    private static final String C_BG_DEEP    = "#050505";
    private static final String C_BORDER     = "#FFFFFF";
    private static final String C_GOLD       = "#FFD93D";
    private static final String C_TEAL       = "#2EC4B6";
    private static final String C_PURPLE     = "#7B68EE";
    private static final String C_RED        = "#F94144";
    private static final String C_BLUE       = "#2D5AA7";
    private static final String C_GREEN      = "#77E047";
    private static final String C_ORANGE     = "#FF8C00";
    private static final String C_TEXT_DARK  = "#050505";
    private static final String C_TEXT_LIGHT = "#FFFFFF";

    private static final int CELL_SIZE = 66;
    private static final int CELL_GAP  = 2;
    private static final int ROWS = Constants.BOARD_ROWS;
    private static final int COLS = Constants.BOARD_COLS;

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

    private final GridPane grid;
    private final StackPane[] cellPanes = new StackPane[Constants.BOARD_SIZE];
    private final Map<String, Image> imageCache = new HashMap<String, Image>();
    private final StackPane playerToken;
    private final StackPane opponentToken;
    private StackPane boardRoot;

    public GameBoardView() {
        grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(CELL_GAP);
        grid.setVgap(CELL_GAP);

        for (int i = 0; i < Constants.BOARD_SIZE; i++) {
            StackPane cell = new StackPane();
            cell.setPrefSize(CELL_SIZE, CELL_SIZE);
            cell.setMinSize(CELL_SIZE, CELL_SIZE);
            cell.setMaxSize(CELL_SIZE, CELL_SIZE);
            cellPanes[i] = cell;
            int[] rc = indexToScreenRowCol(i);
            grid.add(cell, rc[1], rc[0]);
        }

        playerToken   = makeToken(C_GREEN);
        opponentToken = makeToken(C_RED);
    }

    private int[] indexToScreenRowCol(int index) {
        int row = index / COLS;
        int col = index % COLS;
        if (row % 2 == 1) col = COLS - 1 - col;
        return new int[] { (ROWS - 1) - row, col };
    }

    private StackPane makeToken(String rim) {
        Circle ring = new Circle(CELL_SIZE * 0.32);
        ring.setFill(Color.web(C_BG_DEEP));
        ring.setStroke(Color.web(rim));
        ring.setStrokeWidth(3);
        StackPane t = new StackPane(ring);
        t.setMouseTransparent(true);
        return t;
    }

    public void setTokenImage(boolean isPlayer, String monsterName) {
        StackPane token = isPlayer ? playerToken : opponentToken;
        String rim = isPlayer ? C_GREEN : C_RED;
        token.getChildren().clear();

        double r = CELL_SIZE * 0.36;
        Circle ring = new Circle(r);
        ring.setFill(Color.web(C_BG_DEEP));
        ring.setStroke(Color.web(rim));
        ring.setStrokeWidth(3);
        token.getChildren().add(ring);

        Image img = (monsterName == null) ? null
                : loadImage(MONSTER_IMG.get(monsterName.trim().toLowerCase()));
        if (img != null) {
            ImageView iv = new ImageView(img);
            double d = r * 1.8;
            iv.setFitWidth(d);
            iv.setFitHeight(d);
            iv.setPreserveRatio(true);
            Circle clip = new Circle(d / 2.0, d / 2.0, d / 2.0);
            iv.setClip(clip);
            token.getChildren().add(iv);
        } else {
            String letter = (monsterName != null && !monsterName.isEmpty())
                    ? monsterName.substring(0, 1).toUpperCase() : "?";
            Label initial = new Label(letter);
            initial.setTextFill(Color.web(rim));
            initial.setFont(Font.font("Arial", FontWeight.BOLD, 18));
            token.getChildren().add(initial);
        }
    }

    public void renderStaticBoard(Cell[][] boardCells) {
        for (int i = 0; i < Constants.BOARD_SIZE; i++) {
            Cell cell = cellFromEngineGrid(boardCells, i);
            StackPane pane = cellPanes[i];
            pane.getChildren().clear();

            String bg;
            String idxColor = C_TEXT_DARK;
            Node content = null;

            if (cell instanceof DoorCell) {
                DoorCell d = (DoorCell) cell;
                bg = (d.getRole() == Role.SCARER) ? C_PURPLE : C_TEAL;
                idxColor = C_TEXT_LIGHT;
                content = buildDoorContent(d);
            } else if (cell instanceof CardCell) {
                bg = C_RED;
                idxColor = C_TEXT_LIGHT;
                content = buildImageOrFallback("card.png", "?", C_TEXT_LIGHT, 26, 0.7);
            } else if (cell instanceof MonsterCell) {
                bg = C_BLUE;
                idxColor = C_TEXT_LIGHT;
                content = buildMonsterCellContent((MonsterCell) cell);
            } else if (cell instanceof ConveyorBelt) {
                bg = C_GREEN;
                content = buildTransportImageOnly("conveyorbelt.png");
            } else if (cell instanceof ContaminationSock) {
                bg = C_ORANGE;
                content = buildTransportImageOnly("sock.png");
            } else {
                bg = C_GOLD;
                if (i == 0) {
                    content = bigLabel("START", C_TEXT_DARK, 11);
                } else if (i == Constants.WINNING_POSITION) {
                    content = bigLabel("END", C_TEXT_DARK, 11);
                }
            }

            pane.setStyle(
                "-fx-background-color:" + bg + ";" +
                "-fx-background-radius:8;" +
                "-fx-border-color:" + C_BORDER + ";" +
                "-fx-border-width:2;" +
                "-fx-border-radius:8;" +
                "-fx-effect: dropshadow(gaussian, " + bg + ", 10, 0.45, 0, 0);"
            );

            if (content != null) {
                pane.getChildren().add(content);
            }

            Label idx = new Label(String.valueOf(i));
            idx.setTextFill(Color.web(idxColor));
            idx.setFont(Font.font("Arial", FontWeight.BOLD, 9));
            idx.setStyle("-fx-padding:2 0 0 4;");
            StackPane.setAlignment(idx, Pos.TOP_LEFT);
            pane.getChildren().add(idx);
        }
    }

    private Node buildDoorContent(DoorCell d) {
        String file = (d.getRole() == Role.SCARER) ? "door_scarer.png" : "door_laugher.png";
        Image img = loadImage(file);

        StackPane wrap = new StackPane();
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(CELL_SIZE - 6);
            iv.setFitHeight(CELL_SIZE - 8);
            iv.setPreserveRatio(true);
            wrap.getChildren().add(iv);
        }


        Label energy = new Label(String.valueOf(d.getEnergy()));
        energy.setTextFill(Color.web(C_GOLD));
        energy.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 10));
        energy.setStyle(
            "-fx-background-color: rgba(5,5,5,0.78);" +
            "-fx-background-radius: 4;" +
            "-fx-padding: 1 5 1 5;"
        );
        StackPane.setAlignment(energy, Pos.BOTTOM_CENTER);
        StackPane.setMargin(energy, new Insets(0, 0, 3, 0));
        wrap.getChildren().add(energy);

        if (d.isActivated()) {
            wrap.setOpacity(0.45);
            Label x = new Label("X");
            x.setTextFill(Color.web(C_RED));
            x.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 34));
            x.setStyle("-fx-effect: dropshadow(gaussian, black, 4, 0.8, 0, 0);");
            StackPane outer = new StackPane(wrap, x);
            return outer;
        }
        return wrap;
    }

    private Node buildMonsterCellContent(MonsterCell mc) {
        Monster m = mc.getCellMonster();
        if (m == null) return null;

        String file = MONSTER_IMG.get(m.getName().trim().toLowerCase());
        Image img = loadImage(file);

        StackPane wrap = new StackPane();
        if (img != null) {
            double d = CELL_SIZE - 8;
            ImageView iv = new ImageView(img);
            iv.setFitWidth(d);
            iv.setFitHeight(d);
            iv.setPreserveRatio(true);
            Circle clip = new Circle(d / 2.0, d / 2.0, d / 2.0);
            iv.setClip(clip);
            wrap.getChildren().add(iv);
        } else {
            Label l = new Label(m.getName().substring(0, 1).toUpperCase());
            l.setTextFill(Color.web(C_TEXT_LIGHT));
            l.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 26));
            wrap.getChildren().add(l);
        }
        return wrap;
    }

    private Node buildTransportImageOnly(String imageFile) {
        Image img = loadImage(imageFile);
        StackPane wrap = new StackPane();
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setFitWidth(CELL_SIZE);
            iv.setFitHeight(CELL_SIZE);
            iv.setPreserveRatio(true);
            wrap.getChildren().add(iv);
        }
        return wrap;
    }

    private Node buildImageOrFallback(String file, String fallback, String color, int fontSize, double scale) {
        Image img = loadImage(file);
        if (img != null) {
            ImageView iv = new ImageView(img);
            double d = CELL_SIZE * scale;
            iv.setFitWidth(d);
            iv.setFitHeight(d);
            iv.setPreserveRatio(true);
            return iv;
        }
        return bigLabel(fallback, color, fontSize);
    }

    private Label bigLabel(String text, String color, int size) {
        Label l = new Label(text);
        l.setTextFill(Color.web(color));
        l.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, size));
        return l;
    }

    private Image loadImage(String file) {
        if (file == null) return null;
        if (imageCache.containsKey(file)) return imageCache.get(file);
        Image img = null;
        try {
            InputStream in = getClass().getResourceAsStream("/images/" + file);
            if (in != null) img = new Image(in);
        } catch (Exception ignored) {}
        imageCache.put(file, img);
        return img;
    }

    public void placeMonsters(int playerIndex, int opponentIndex) {
        detach(playerToken);
        detach(opponentToken);
        if (playerIndex == opponentIndex) {
            StackPane c = cellPanes[playerIndex];
            c.getChildren().addAll(opponentToken, playerToken);
            StackPane.setAlignment(opponentToken, Pos.TOP_RIGHT);
            StackPane.setAlignment(playerToken, Pos.BOTTOM_LEFT);
        } else {
            cellPanes[playerIndex].getChildren().add(playerToken);
            cellPanes[opponentIndex].getChildren().add(opponentToken);
            StackPane.setAlignment(playerToken, Pos.CENTER);
            StackPane.setAlignment(opponentToken, Pos.CENTER);
        }
    }

    public void animateTokenTo(boolean isPlayer, int from, int to, int otherIdx, Runnable onFinished) {
        final StackPane token = isPlayer ? playerToken : opponentToken;
        final StackPane other = isPlayer ? opponentToken : playerToken;

        detach(other);
        cellPanes[otherIdx].getChildren().add(other);
        StackPane.setAlignment(other, Pos.CENTER);

        if (from == to) {
            placeSingle(token, to);
            if (onFinished != null) onFinished.run();
            return;
        }

        List<Integer> path = new ArrayList<Integer>();
        int dir = (to > from) ? 1 : -1;
        int cur = from;
        while (cur != to) {
            cur += dir;
            if (cur < 0) cur = 0;
            if (cur > Constants.BOARD_SIZE - 1) cur = Constants.BOARD_SIZE - 1;
            path.add(cur);
        }

        placeSingle(token, from);
        final Timeline tl = new Timeline();
        for (int i = 0; i < path.size(); i++) {
            final int cellIdx = path.get(i);
            tl.getKeyFrames().add(new KeyFrame(Duration.millis(110 * (i + 1)), ev -> {
                placeSingle(token, cellIdx);
                if (cellIdx == otherIdx) {
                    StackPane.setAlignment(other, Pos.TOP_RIGHT);
                    StackPane.setAlignment(token, Pos.BOTTOM_LEFT);
                } else {
                    StackPane.setAlignment(other, Pos.CENTER);
                }
            }));
        }
        tl.setOnFinished(ev -> {
            placeSingle(token, to);
            if (to == otherIdx) {
                detach(other);
                cellPanes[otherIdx].getChildren().add(other);
                StackPane.setAlignment(other, Pos.TOP_RIGHT);
                StackPane.setAlignment(token, Pos.BOTTOM_LEFT);
            }
            if (onFinished != null) onFinished.run();
        });
        tl.play();
    }

    private void placeSingle(StackPane token, int idx) {
        detach(token);
        cellPanes[idx].getChildren().add(token);
        StackPane.setAlignment(token, Pos.CENTER);
    }

    private void detach(StackPane t) {
        if (t.getParent() instanceof StackPane) {
            ((StackPane) t.getParent()).getChildren().remove(t);
        }
    }

    private Cell cellFromEngineGrid(Cell[][] b, int index) {
        int row = index / COLS;
        int col = index % COLS;
        if (row % 2 == 1) col = COLS - 1 - col;
        return b[row][col];
    }

    public Region getNode() {
        if (boardRoot != null) return boardRoot;
        boardRoot = new StackPane(grid);
        boardRoot.setStyle(
            "-fx-background-color:" + C_BG_DEEP + ";" +
            "-fx-border-color:" + C_BORDER + ";" +
            "-fx-border-width:3;" +
            "-fx-border-radius:14;" +
            "-fx-background-radius:14;" +
            "-fx-padding:10;"
        );
        int boardPx = CELL_SIZE * COLS + (COLS - 1) * CELL_GAP + 26;
        boardRoot.setMinSize(boardPx, boardPx);
        boardRoot.setPrefSize(boardPx, boardPx);
        boardRoot.setMaxSize(boardPx, boardPx);
        return boardRoot;
    }

    public StackPane getCellPane(int i)    { return cellPanes[i]; }
    public StackPane getPlayerToken()      { return playerToken; }
    public StackPane getOpponentToken()    { return opponentToken; }
}
