package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.util.TimeUtil;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitTask;

public class GameTimerManager {

    private static volatile GameTimerManager instance;

    @Getter
    private long gameStartTime = 0;

    @Getter
    private boolean running = false;

    private BukkitTask timerTask;
    private final GameManager gameManager;

    private GameTimerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public static GameTimerManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("GameTimerManager not initialized! Call initialize(GameManager) first.");
        }
        return instance;
    }

    public static void initialize(GameManager gameManager) {
        if (instance == null) {
            synchronized (GameTimerManager.class) {
                if (instance == null) {
                    instance = new GameTimerManager(gameManager);
                }
            }
        }
    }

    public void start() {
        if (running) {
            return;
        }

        gameStartTime = System.currentTimeMillis();
        running = true;

        timerTask = Bukkit.getScheduler().runTaskTimer(
                gameManager.getPlugin(),
                this::tick,
                0L,
                20L
        );
    }

    private void tick() {
        if (!running) {
            return;
        }

        int elapsed = getElapsedSeconds();

        if (elapsed % 60 == 0) {
            Bukkit.getOnlinePlayers().forEach(players -> players.sendMessage(Messages.PREFIX + ChatColor.WHITE + getFormattedTime()));
        }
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
        if (!running || gameStartTime == 0) {
            return 0;
        }
        return (int) ((System.currentTimeMillis() - gameStartTime) / 1000);
    }

    public int getElapsedMinutes() {
        return getElapsedSeconds() / 60;
    }

    public String getFormattedTime() {
        int totalSeconds = getElapsedSeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%d:%02d:%02d", hours, minutes, seconds);
        }
        return String.format("%d:%02d", minutes, seconds);
    }
}