package game.gui.view;

import game.engine.Role;
import game.engine.monsters.Monster;
import game.gui.controller.ActionsController;
import game.gui.controller.AppState;
import game.gui.controller.BaseController;
import game.gui.controller.GameBoardController;
import game.gui.controller.MonsterPanelController;
import game.gui.controller.RefreshHub;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public final class GameScreen {

    private static final String C_BG = "#050505";

    private static Stage currentStage;

    private GameScreen() { }

    
    public static Stage getStage() { return currentStage; }

    
    public static boolean checkWinAndShowEnd() {
        if (currentStage == null) return false;
        if (!AppState.getInstance().isGameStarted()) return false;
        Monster winner = AppState.getInstance().getGame().getWinner();
        if (winner == null) return false;
        Monster player   = AppState.getInstance().getGame().getPlayer();
        Monster opponent = AppState.getInstance().getGame().getOpponent();
        Monster loser    = (winner == player) ? opponent : player;
        DoorDashEndScreen.show(currentStage, winner, loser);
        return true;
    }

    public static void show(Stage stage, Role side) {
        System.out.println("[GameScreen.show] v4 unified-theme rewrite");
        currentStage = stage;

        try {
            AppState.getInstance().startNewGame(side);
        } catch (Exception ex) {
            System.out.println("Could not start game: " + ex.getMessage());
            return;
        }

        StatusEffectPopup statusPopup = new StatusEffectPopup();

        GameBoardView boardView = new GameBoardView();
        new GameBoardController(boardView);

        ActionsController actions = new ActionsController();

        final MonsterPanelController playerPanel = new MonsterPanelController(
                AppState.getInstance().getGame().getPlayer(),
                true, statusPopup);
        final MonsterPanelController opponentPanel = new MonsterPanelController(
                AppState.getInstance().getGame().getOpponent(),
                false, statusPopup);


        BorderPane center = new BorderPane();
        center.setStyle("-fx-background-color:" + C_BG + ";");
        center.setPadding(new Insets(10, 8, 10, 8));

        Region topBar = (Region) actions.getTopBar();
        BorderPane.setMargin(topBar, new Insets(0, 0, 8, 0));
        center.setTop(topBar);

        Region bottomBar = (Region) actions.getBottomBar();
        ScrollPane cardScroll = new ScrollPane(bottomBar);
        cardScroll.setFitToHeight(true);
        cardScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        cardScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        cardScroll.setStyle(
                "-fx-background:" + C_BG + ";" +
                "-fx-background-color:" + C_BG + ";" +
                "-fx-border-color:transparent;");
        cardScroll.setMinHeight(96);
        cardScroll.setPrefHeight(102);
        cardScroll.setMaxHeight(108);
        BorderPane.setMargin(cardScroll, new Insets(8, 0, 0, 0));
        center.setBottom(cardScroll);

        center.setCenter(boardView.getNode());
        BorderPane.setAlignment(boardView.getNode(), Pos.CENTER);


        BorderPane outer = new BorderPane();
        outer.setStyle("-fx-background-color:" + C_BG + ";");
        outer.setPadding(new Insets(8));
        outer.setLeft(playerPanel.getPanel());
        outer.setRight(opponentPanel.getPanel());
        outer.setCenter(center);

        BorderPane.setMargin(playerPanel.getPanel(),   new Insets(0, 8, 0, 0));
        BorderPane.setMargin(opponentPanel.getPanel(), new Insets(0, 0, 0, 8));

        playerPanel.getPanel().setMaxHeight(Double.MAX_VALUE);
        opponentPanel.getPanel().setMaxHeight(Double.MAX_VALUE);
        BorderPane.setAlignment(playerPanel.getPanel(),   Pos.TOP_CENTER);
        BorderPane.setAlignment(opponentPanel.getPanel(), Pos.TOP_CENTER);

        StackPane root = new StackPane(outer, statusPopup);
        root.setStyle("-fx-background-color:" + C_BG + ";");

        Scene scene = new Scene(root, 1400, 960);

        CheatKeys.attach(scene);
        stage.setOnCloseRequest(e -> {
            javafx.application.Platform.exit();
            System.exit(0);
        });




        new BaseController() {
            @Override public void refresh() {
                playerPanel.refresh(actions == null ? 1 : actions.getTurnCount());
                opponentPanel.refresh(actions == null ? 1 : actions.getTurnCount());
            }
        };

        stage.setTitle("DoorDasH: Scare vs Laugh Touchdown");
        stage.setResizable(true);
        stage.setMaximized(false);
        stage.setScene(scene);
        stage.setWidth(1400);
        stage.setHeight(960);
        stage.centerOnScreen();
        stage.show();

        RefreshHub.getInstance().refreshAll();
    }
}
