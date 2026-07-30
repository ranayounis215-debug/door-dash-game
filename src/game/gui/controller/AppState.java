package game.gui.controller;

import java.io.IOException;

import game.engine.Game;
import game.engine.Role;


public final class AppState {

    private static AppState instance;     

    private Game game;                   
    private Role chosenSide;              

    private AppState() {                  
        this.game = null;
        this.chosenSide = null;
    }

    public static AppState getInstance() {
        if (instance == null) {
            instance = new AppState();
        }
        return instance;
    }

    public void startNewGame(Role side) throws IOException {
        this.chosenSide = side;
        this.game = new Game(side);      
    }

    public Game getGame() {
        return game;
    }


    public Role getChosenSide() {
        return chosenSide;
    }

   
    public boolean isGameStarted() {
        return game != null;
    }

    
    public void reset() {
        this.game = null;
        this.chosenSide = null;
    }
}
