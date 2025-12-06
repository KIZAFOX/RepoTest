package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.GameTimerEvent;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * Gestionnaire du timer de jeu
 * Pattern: Singleton thread-safe
 */
public class GameTimerManager {

    private static volatile GameTimerManager instance;
    private static LeagueUHC plugin;

    @Getter
    private long gameStartTime = 0;

    @Getter
    private boolean running = false;

    private BukkitTask timerTask;

    private GameTimerManager() {}

    /**
     * Initialise le singleton avec le plugin
     * DOIT être appelé avant getInstance()
     */
    public static void initialize(LeagueUHC pluginInstance) {
        if (plugin == null) {
            synchronized (GameTimerManager.class) {
                if (plugin == null) {
                    plugin = pluginInstance;
                    instance = new GameTimerManager();
                }
            }
        }
    }

    /**
     * Récupère l'instance du singleton
     */
    public static GameTimerManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException(
                    "GameTimerManager not initialized! Call initialize(LeagueUHC) first."
            );
        }
        return instance;
    }

    /**
     * Démarre le timer
     */
    public void start() {
        if (running) {
            return;
        }

        gameStartTime = System.currentTimeMillis();
        running = true;

        timerTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (!running) {
                    cancel();
                    return;
                }

                tick();
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    /**
     * Tick du timer (appelé chaque seconde)
     */
    private void tick() {
        long currentTime = System.currentTimeMillis();
        GameTimerEvent event = new GameTimerEvent(gameStartTime, currentTime);

        // Publier l'événement
        GameEventBus.getInstance().publish(event);

        // Broadcast périodique
        int elapsed = event.getElapsedSeconds();
        if (elapsed % 60 == 0 && elapsed > 0) {
            Bukkit.getOnlinePlayers().forEach(p ->
                    p.sendMessage(Messages.PREFIX + " " + ChatColor.WHITE + event.getFormattedTime())
            );
        }
    }

    /**
     * Arrête le timer
     */
    public void stop() {
        running = false;
        if (timerTask != null) {
            timerTask.cancel();
            timerTask = null;
        }
    }

    /**
     * Réinitialise le timer
     */
    public void reset() {
        stop();
        gameStartTime = 0;
    }

    /**
     * Récupère le temps écoulé en secondes
     */
    public int getElapsedSeconds() {
        if (!running || gameStartTime == 0) {
            return 0;
        }
        return (int) ((System.currentTimeMillis() - gameStartTime) / 1000);
    }

    /**
     * Récupère le temps écoulé en minutes
     */
    public int getElapsedMinutes() {
        return getElapsedSeconds() / 60;
    }

    /**
     * Récupère le temps formaté (MM:SS ou HH:MM:SS)
     */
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

    /**
     * Vérifie si un temps spécifique est atteint
     */
    public boolean hasReached(int minutes) {
        return getElapsedMinutes() >= minutes;
    }

    /**
     * Réinitialise le singleton (pour tests)
     */
    public static void resetInstance() {
        if (instance != null) {
            instance.stop();
        }
        instance = null;
        plugin = null;
    }
}