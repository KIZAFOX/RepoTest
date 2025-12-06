package fr.leagueuhc.uhc.game.event.events;

import lombok.Getter;

@Getter
public class PvPEvent {
    private final boolean enabled;

    public PvPEvent(boolean enabled) {
        this.enabled = enabled;
    }
}