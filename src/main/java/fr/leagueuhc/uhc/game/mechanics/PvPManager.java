package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.PvPEvent;
import lombok.Getter;

@Getter
public class PvPManager {

    private static final PvPManager INSTANCE = new PvPManager();

    private boolean enabled;

    private PvPManager() {
        this.enabled = false;
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        this.enabled = enabled;

        GameEventBus.getInstance().publish(new PvPEvent(enabled));
    }

    public void enable() {
        setEnabled(true);
    }

    public void disable() {
        setEnabled(false);
    }

    public static PvPManager getInstance() {
        return INSTANCE;
    }
}