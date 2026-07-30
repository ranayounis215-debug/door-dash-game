package game.gui.controller;

import game.engine.Constants;
import game.engine.Role;
import game.engine.monsters.*;
import game.gui.view.MonsterPanel;
import game.gui.view.MonsterUIConfig;
import game.gui.view.StatusEffectPopup;


public class MonsterPanelController {

    
    private final Monster    monster;  
    private final MonsterPanel panel;  

    public MonsterPanelController(Monster monster,boolean isPlayer,StatusEffectPopup popup) {
        this.monster = monster;     
        MonsterUIConfig cfg = MonsterUIConfig.forName(monster.getName());      
        String origRole = monster.getOriginalRole().name();      
        this.panel = new MonsterPanel(isPlayer, cfg, origRole, popup);
        refresh(1);
    }

  
    public void refresh(int turnNumber) {

        String currRole = monster.getRole().name();             
        int energy   = monster.getEnergy();
        int position = monster.getPosition();
        boolean hasShield = monster.isShielded();
        int frozenTurns = monster.isFrozen() ? 1 : 0;   
        int momentumTurns = (monster instanceof Dasher)
            ? ((Dasher) monster).getMomentumTurns(): 0;
        int focusTurns = (monster instanceof MultiTasker)
            ? ((MultiTasker) monster).getNormalSpeedTurns() : 0;

        
        int confusedTurns = monster.getConfusionTurns();
        String cellType = deriveCellType(position);
        int monsterTurnsLeft = Math.max(momentumTurns,
                               Math.max(focusTurns, confusedTurns));

        panel.update(
            currRole,
            energy,
            position,
            cellType,
            hasShield,
            frozenTurns,
            momentumTurns,
            focusTurns,
            confusedTurns,
            turnNumber,
            monsterTurnsLeft
        );
    }

  
    public void onEnergyLost() {
        panel.flashEnergyLoss();
    }

    
    public void onShieldBlocked() {
        panel.flashShieldBlock();
    }

    
    public void onFreezeSkip() {
        panel.showFreezeSkip();
    }

   
    public MonsterPanel getPanel() {
        return panel;
    }

    
    private String deriveCellType(int position) {
        
        for (int idx : Constants.MONSTER_CELL_INDICES)
            if (idx == position) return "Monster Cell";

        
        for (int idx : Constants.CARD_CELL_INDICES)
            if (idx == position) return "Card Cell";

        
        for (int idx : Constants.CONVEYOR_CELL_INDICES)
            if (idx == position) return "Conveyor Belt";

        
        for (int idx : Constants.SOCK_CELL_INDICES)
            if (idx == position) return "Contamination Sock";

        
        if (position % 2 == 1) {
           
            int doorNumber = (position - 1) / 2;
            return (doorNumber % 2 == 0) ? "Door (Scarer)" : "Door (Laugher)";
        }

        return "Normal Cell";
    }
}
