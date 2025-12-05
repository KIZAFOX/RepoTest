package fr.leagueuhc.uhc.game.state;

import lombok.Getter;

@Getter
public enum GameState {
    IDLE("IDLE"),
    STARTING("STARTING"),
    PLAYING("PLAYING"),
    ENDING("ENDING"),
    FINISHED("FINISHED");

    private final String name;

    GameState(String name) {
        this.name = name;
    }
}