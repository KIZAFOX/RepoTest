package fr.leagueuhc.uhc.game.event.events;

import lombok.Getter;

@Getter
public class GameTimerEvent {
    private final long gameStartTime;
    private final long currentTime;
    private final int elapsedSeconds;
    private final String formattedTime;

    public GameTimerEvent(long gameStartTime, long currentTime) {
        this.gameStartTime = gameStartTime;
        this.currentTime = currentTime;
        this.elapsedSeconds = (int) ((currentTime - gameStartTime) / 1000);
        this.formattedTime = formatTime(elapsedSeconds);
    }

    public int getElapsedMinutes() {
        return elapsedSeconds / 60;
    }

    private String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }
}