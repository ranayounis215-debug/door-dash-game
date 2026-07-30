package game.gui.controller;

import java.util.ArrayList;
import java.util.List;


public final class RefreshHub {

    private static RefreshHub instance;

    
    private final List<BaseController> listeners;

    private RefreshHub() {
        this.listeners = new ArrayList<>();
    }

    public static RefreshHub getInstance() {
        if (instance == null) {
            instance = new RefreshHub();
        }
        return instance;
    }

    
    public void register(BaseController controller) {
        if (controller != null && !listeners.contains(controller)) {
            listeners.add(controller);
        }
    }

    
    public void unregister(BaseController controller) {
        listeners.remove(controller);
    }

    
    public void refreshAll() {
        
        for (BaseController c : new ArrayList<>(listeners)) {
            c.refresh();
        }
    }

    public void clear() {
        listeners.clear();
    }
}
