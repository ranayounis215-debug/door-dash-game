package game.gui.controller;

import game.engine.Game;
import game.gui.view.GameBoardView;

public class GameBoardController extends BaseController {

    private final GameBoardView view;
    private int lastPlayerPos = -1;
    private int lastOpponentPos = -1;

    public GameBoardController(GameBoardView view) {
        super();                 
        this.view = view;
        refresh();
    }

    @Override
    public void refresh() {
        if (!appState.isGameStarted()) {
            return;                         
        }

        Game game = getGame();
        view.renderStaticBoard(game.getBoard().getBoardCells());

        int playerPos   = game.getPlayer().getPosition();
        int opponentPos = game.getOpponent().getPosition();

        
        if (lastPlayerPos < 0 || lastOpponentPos < 0) {
            view.setTokenImage(true,  game.getPlayer().getName());
            view.setTokenImage(false, game.getOpponent().getName());
            view.placeMonsters(playerPos, opponentPos);
            lastPlayerPos = playerPos;
            lastOpponentPos = opponentPos;
            return;
        }

        boolean pMoved = playerPos != lastPlayerPos;
        boolean oMoved = opponentPos != lastOpponentPos;

        if (!pMoved && !oMoved) {
            view.placeMonsters(playerPos, opponentPos);
            return;
        }

        final int fp = lastPlayerPos, fo = lastOpponentPos;
        final int np = playerPos, no = opponentPos;
        lastPlayerPos = playerPos;
        lastOpponentPos = opponentPos;

        if (pMoved && !oMoved) {
            view.animateTokenTo(true, fp, np, no,
                () -> view.placeMonsters(np, no));
        } else if (oMoved && !pMoved) {
            view.animateTokenTo(false, fo, no, np,
                () -> view.placeMonsters(np, no));
        } else {
            view.animateTokenTo(true, fp, np, fo, () ->
                view.animateTokenTo(false, fo, no, np,
                    () -> view.placeMonsters(np, no)));
        }
    }

    public GameBoardView getView() {
        return view;
    }
}