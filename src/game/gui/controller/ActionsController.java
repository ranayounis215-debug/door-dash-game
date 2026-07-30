package game.gui.controller;

import java.util.ArrayList;

import game.engine.Constants;
import game.engine.Game;
import game.engine.cards.Card;
import game.engine.cells.CardCell;
import game.engine.cells.Cell;
import game.engine.cells.ContaminationSock;
import game.engine.cells.ConveyorBelt;
import game.engine.cells.DoorCell;
import game.engine.cells.MonsterCell;
import game.engine.cells.TransportCell;
import game.engine.exceptions.InvalidMoveException;
import game.engine.exceptions.OutOfEnergyException;
import game.engine.monsters.Dasher;
import game.engine.monsters.Monster;
import game.engine.monsters.MultiTasker;
import game.gui.view.ActionsView;
import game.gui.view.CardsView;
import game.gui.view.GameScreen;
import game.gui.view.PopupView;
import game.gui.view.SoundFX;

import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class ActionsController extends BaseController {

    private final ActionsView actionsView;
    private final CardsView   cardsView;
    private Monster lastKnownCurrent = null;
    private int turnCount = 0;
    private boolean opponentScheduled = false;

    public ActionsController() {
        super();
        actionsView = new ActionsView();
        cardsView   = new CardsView();
        actionsView.setOnRollDice(this::handleRoll);
        actionsView.setOnActivatePowerup(this::handlePowerup);
    }

    public int getTurnCount() { return turnCount + 1; }

    public javafx.scene.Node getTopBar()    { return actionsView.getNode(); }
    public javafx.scene.Node getBottomBar() { return cardsView.getNode(); }
    public CardsView getCardsView()         { return cardsView; }

    @Override
    public void refresh() {
        Game game = getGame();
        if (game == null) {
            actionsView.setTurnInfo("Waiting for game to start");
            actionsView.setCurrentPlayerInfo("");
            actionsView.setRollEnabled(false);
            actionsView.setPowerupEnabled(false);
            return;
        }

        Monster current  = game.getCurrent();
        Monster player   = game.getPlayer();
        boolean isMyTurn = (current == player);

        if (current != lastKnownCurrent) {
            actionsView.resetPowerupForNewTurn();      
            actionsView.clearEventMessage();
            lastKnownCurrent = current;
        }

        String whose = isMyTurn ? "Your Turn" : "Opponent's Turn";
        actionsView.setTurnInfo("Turn " + (turnCount + 1) + " - " + whose);

        String monsterType = current.getClass().getSimpleName();

        StringBuilder status = new StringBuilder();
        if (current.isShielded())  status.append("  [SHIELD]");
        if (current.isFrozen())    status.append("  [FROZEN]");
        if (current.isConfused())  status.append("  [CONFUSED ").append(current.getConfusionTurns()).append("t]");
        if (current instanceof Dasher) {
            int m = ((Dasher) current).getMomentumTurns();
            if (m > 0) status.append("  [MOMENTUM ").append(m).append("t]");
        }
        if (current instanceof MultiTasker) {
            int f = ((MultiTasker) current).getNormalSpeedTurns();
            if (f > 0) status.append("  [FOCUS ").append(f).append("t]");
        }

        String roleInfo = current.getRole().toString();
        if (current.isConfused()) roleInfo += " (originally " + current.getOriginalRole() + ")";

        actionsView.setCurrentPlayerInfo(
            current.getName() + " [" + monsterType + "] - " +
            roleInfo + " - Energy: " + current.getEnergy() + status
        );

        boolean gameOver = game.getWinner() != null;
        actionsView.setRollEnabled(isMyTurn && !gameOver);
        actionsView.setPowerupEnabled(isMyTurn && !gameOver
                                       && current.getEnergy() >= Constants.POWERUP_COST);

        if (gameOver) {
            actionsView.setTurnInfo("Game Over");
            actionsView.setRollEnabled(false);
            actionsView.setPowerupEnabled(false);
        }
    }

    
    private void handleRoll() {
        SoundFX.play(SoundFX.CLICK, 0.5);
        playOneTurn(true);
    }


    private void handlePowerup() {
        Game game = getGame();
        if (game == null) return;
        try {
            game.usePowerup();
            SoundFX.play(SoundFX.MAGIC, 0.7);
            actionsView.setEventMessage(
                "Powerup activated! Cost " + Constants.POWERUP_COST + " energy");
        } catch (OutOfEnergyException e) {
            PopupView.showError(e.getMessage());
        }
        RefreshHub.getInstance().refreshAll();
        if (!GameScreen.checkWinAndShowEnd()) {
            scheduleOpponentTurnIfNeeded();
        }
    }

  
    private void playOneTurn(boolean humanTriggered) {
        Game game = getGame();
        if (game == null) return;
        if (game.getWinner() != null) return;

        Monster mover          = game.getCurrent();
        Monster other          = (mover == game.getPlayer()) ? game.getOpponent() : game.getPlayer();
        int     positionBefore = mover.getPosition();
        int     moverEnergyBef = mover.getEnergy();
        int     otherEnergyBef = other.getEnergy();
        boolean shieldedBefore = mover.isShielded();
        boolean wasFrozen      = mover.isFrozen();

        double  moveMultiplier   = 1.0;
        boolean rollIsAmbiguous  = false;
        if (mover instanceof Dasher) {
            int m = ((Dasher) mover).getMomentumTurns();
            moveMultiplier = (m > 0) ? 3.0 : 2.0;
        } else if (mover instanceof MultiTasker) {
            int f = ((MultiTasker) mover).getNormalSpeedTurns();
            if (f > 0) { moveMultiplier = 1.0; }
            else { moveMultiplier = 0.5; rollIsAmbiguous = true; }
        }

        Card pendingCard = null;
        ArrayList<Card> pile = game.getBoard().getCards();
        if (pile != null && !pile.isEmpty()) pendingCard = pile.get(0);

        boolean turnAccepted = false;
        try {
            game.playTurn();
            turnAccepted = true;

            if (wasFrozen) {
                turnCount++;
                PopupView.showFrozen(mover.getName());
            } else {
                turnCount++;

                int positionAfter = mover.getPosition();

                Cell landedCell = game.getBoard()
                        .getBoardCells()
                        [indexToRow(positionAfter)]
                        [indexToCol(positionAfter)];

                boolean teleported =
                        (landedCell instanceof CardCell) ||
                        (landedCell instanceof TransportCell);

                int detectedRoll = -1;
                int delta = positionAfter - positionBefore;
                if (delta < 0) delta += Constants.BOARD_SIZE;

                if (teleported) {
                    actionsView.setEventMessage(
                        "Rolled - then a cell effect moved the monster");
                } else if (rollIsAmbiguous) {
                    int low  = delta * 2;
                    int high = delta * 2 + 1;
                    if (low >= 1 && high <= 6) {
                        actionsView.setEventMessage("Rolled " + low + " or " + high + " (halved)");
                        detectedRoll = low;
                    } else {
                        actionsView.setEventMessage("Moved " + delta + " cells (halved)");
                    }
                } else {
                    int roll = (int) Math.round(delta / moveMultiplier);
                    if (roll >= 1 && roll <= 6) {
                        actionsView.setDiceResult(roll);
                        detectedRoll = roll;
                    } else {
                        actionsView.setEventMessage("Moved " + delta + " cells");
                    }
                }

                if (landedCell instanceof CardCell && pendingCard != null) {
                    String cardName = pendingCard.getName();
                    actionsView.setEventMessage("Card drawn: " + cardName);
                    cardsView.revealNextCard(cardName);
                }


                if (detectedRoll >= 1 && detectedRoll <= 6) {
                    actionsView.setDiceResult(detectedRoll, teleported ? 0 : delta);
                }


                if (humanTriggered) {
                    pendingLandingPopup = buildLandingPopup(landedCell, mover, pendingCard,
                                                            moverEnergyBef, otherEnergyBef,
                                                            shieldedBefore);
                }
            }
        } catch (InvalidMoveException e) {
            if (humanTriggered) {
                PopupView.showError(e.getMessage());
            } else {
                actionsView.setEventMessage("Opponent rolled - move blocked, retrying");
            }
        }

        RefreshHub.getInstance().refreshAll();


        if (pendingLandingPopup != null) {
            Runnable r = pendingLandingPopup;
            pendingLandingPopup = null;
            r.run();
        }

        if (!GameScreen.checkWinAndShowEnd()) {
            if (turnAccepted) {
                scheduleOpponentTurnIfNeeded();
            } else if (!humanTriggered) {
                opponentScheduled = false;
                scheduleOpponentTurnIfNeeded();
            }
        }
    }

    
    private Runnable buildLandingPopup(Cell landedCell, Monster mover, Card pendingCard,
                                       int moverEnergyBefore, int otherEnergyBefore,
                                       boolean shieldedBefore) {
        if (landedCell == null) return null;

        if (landedCell instanceof CardCell && pendingCard != null) {
            final String cardName = pendingCard.getName();
            final String cardDesc = pendingCard.getDescription();
            return () -> {
                SoundFX.play(SoundFX.SELECT, 0.6);
                PopupView.showCardDrawn(cardName, cardDesc);
            };
        }
        if (landedCell instanceof DoorCell) {
            final DoorCell d = (DoorCell) landedCell;
            final String role = d.getRole().name();
            final int doorEnergy = d.getEnergy();
            final int delta = mover.getEnergy() - moverEnergyBefore;
           
            final boolean shielded = shieldedBefore && (d.getRole() != mover.getRole()) && delta == 0;
            final String monsterName = mover.getName();
            return () -> {
                SoundFX.play(SoundFX.DOOR, 0.7);
                PopupView.showDoorLanded(monsterName, role, doorEnergy, delta, shielded);
            };
        }
        if (landedCell instanceof MonsterCell) {
            final MonsterCell mc = (MonsterCell) landedCell;
            final Monster cellMon = mc.getCellMonster();
            if (cellMon == null) return null;
            final boolean sameRole = (cellMon.getRole() == mover.getRole());
            final String landingName = mover.getName();
            final String landingRole = mover.getRole().name();
            final String cellName = cellMon.getName();
            final String cellRole = cellMon.getRole().name();
            return () -> {
                SoundFX.play(SoundFX.MAGIC, 0.6);
                PopupView.showMonsterCellLanded(landingName, landingRole,
                                                cellName, cellRole,
                                                sameRole);
            };
        }
        if (landedCell instanceof ConveyorBelt) {
            final int eff = ((ConveyorBelt) landedCell).getEffect();
            return () -> {
                SoundFX.play(SoundFX.SELECT, 0.6);
                PopupView.showConveyorLanded(eff);
            };
        }
        if (landedCell instanceof ContaminationSock) {
            final int eff = ((ContaminationSock) landedCell).getEffect();
            final boolean shieldBlock = shieldedBefore && (mover.getEnergy() >= moverEnergyBefore - 50);
            return () -> {
                SoundFX.play(SoundFX.DOOR_END, 0.6);
                PopupView.showSockLanded(eff, shieldBlock);
            };
        }
        return null;
    }

    private Runnable pendingLandingPopup = null;

    private void scheduleOpponentTurnIfNeeded() {
        Game game = getGame();
        if (game == null) return;
        if (game.getWinner() != null) return;
        if (game.getCurrent() == game.getPlayer()) return;
        if (opponentScheduled) return;

        opponentScheduled = true;
        PauseTransition pause = new PauseTransition(Duration.millis(1100));
        pause.setOnFinished(e -> {
            opponentScheduled = false;
            doOpponentTurn();
        });
        pause.play();
    }

    private void doOpponentTurn() {
        Game game = getGame();
        if (game == null) return;
        if (game.getWinner() != null) return;
        if (game.getCurrent() == game.getPlayer()) return;

        Monster opp = game.getCurrent();
        
        if (!opp.isFrozen()
            && opp.getEnergy() >= Constants.POWERUP_COST + 250
            && Math.random() < 0.35) {
            try {
                game.usePowerup();
                actionsView.setEventMessage(
                    "Opponent activated powerup! (-" + Constants.POWERUP_COST + " energy)");
                RefreshHub.getInstance().refreshAll();
            } catch (OutOfEnergyException ignored) {}
        }

        playOneTurn(false);
    }

    private int indexToRow(int index) {
        return index / Constants.BOARD_COLS;
    }

    private int indexToCol(int index) {
        int row = index / Constants.BOARD_COLS;
        int col = index % Constants.BOARD_COLS;
        return (row % 2 == 1) ? (Constants.BOARD_COLS - 1 - col) : col;
    }
}
