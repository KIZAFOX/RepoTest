package fr.leagueuhc.uhc.game.event.events;

import lombok.Getter;

@Getter
public class MovementFreezeEvent {
    private final boolean frozen;

    public MovementFreezeEvent(boolean frozen) {
        this.frozen = frozen;
    }
}