package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.game.GameManager;

import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.GameTimerEvent;
import lombok.Getter;

import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public class GameTimerManager {
    private final GameManager gameManager;
    @Getter private long gameStartTime = 0;
    @Getter private boolean running = false;
    private BukkitTask timerTask;

    public GameTimerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void start() {
        if (running) return;

        gameStartTime = System.currentTimeMillis();
        running = true;

        timerTask = Bukkit.getScheduler().runTaskTimer(
                gameManager.getPlugin(),
                () -> {
                    if (!running) return;
                    GameEventBus.getInstance().publish(new GameTimerEvent(gameStartTime, System.currentTimeMillis()));
                },
                0L, 20L
        );
    }

    public void stop() {
        running = false;
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }

    public void reset() {
        stop();
        gameStartTime = 0;
    }

    public int getElapsedSeconds() {
        if (!running || gameStartTime == 0) return 0;
        return (int) ((System.currentTimeMillis() - gameStartTime) / 1000);
    }

    public String getFormattedTime() {
        int totalSeconds = getElapsedSeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        return hours > 0
                ? String.format("%d:%02d:%02d", hours, minutes, seconds)
                : String.format("%d:%02d", minutes, seconds);
    }
}