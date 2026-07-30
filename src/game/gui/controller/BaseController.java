package game.gui.controller;

import game.engine.Game;


public abstract class BaseController {

    
    protected final AppState appState;

    protected BaseController() {
        this.appState = AppState.getInstance();

        RefreshHub.getInstance().register(this);
    }

    
    protected Game getGame() {
        return appState.getGame();
    }

    protected AppState getAppState() {
        return appState;
    }

    public abstract void refresh();
}

