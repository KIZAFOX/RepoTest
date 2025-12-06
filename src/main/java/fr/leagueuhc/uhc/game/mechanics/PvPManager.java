package fr.leagueuhc.uhc.game.mechanics;

import lombok.Getter;
import lombok.Setter;

@Setter
public class PvPManager {

    private static volatile PvPManager instance;

    @Getter
    private volatile boolean enabled = false;

    private PvPManager() {}

    public static PvPManager getInstance() {
        if (instance == null) {
            synchronized (PvPManager.class) {
                if (instance == null) {
                    instance = new PvPManager();
                }
            }
        }
        return instance;
    }

    public void enable() {
        setEnabled(true);
    }

    public void disable() {
        setEnabled(false);
    }

    public void toggle() {
        setEnabled(!enabled);
    }
}