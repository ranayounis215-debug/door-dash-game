package game.gui.view;

import game.engine.Constants;
import game.engine.monsters.Monster;
import game.gui.controller.AppState;
import game.gui.controller.RefreshHub;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;


public final class CheatKeys {

    private CheatKeys() { }

    public static void attach(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (!AppState.getInstance().isGameStarted()) return;
            Monster player = AppState.getInstance().getGame().getPlayer();
            if (player == null) return;

            if (e.getCode() == KeyCode.W) {

                player.setEnergy(Constants.WINNING_ENERGY + 1000);
                player.setPosition(Constants.WINNING_POSITION);
                RefreshHub.getInstance().refreshAll();
                GameScreen.checkWinAndShowEnd();
            } else if (e.getCode() == KeyCode.E) {
                player.setEnergy(Constants.WINNING_ENERGY + 1000);
                RefreshHub.getInstance().refreshAll();
                GameScreen.checkWinAndShowEnd();
            }
        });
    }
}
