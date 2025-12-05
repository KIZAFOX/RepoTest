package fr.leagueuhc.uhc.config;

import fr.leagueuhc.uhc.LeagueUHC;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;

@Getter
public class Settings {
    private final LeagueUHC plugin;
    private final FileConfiguration config;

    // Game settings
    private int maxPlayers;
    private int countdown;
    private int pvpDelay;

    // Border settings
    private int borderInitialSize;
    private int borderFinalSize;
    private int borderShrinkDelay;
    private int borderShrinkDuration;

    // World settings
    private String worldName;
    private String worldType;
    private boolean generateStructures;
    private int pregenRadius;

    // Effects settings
    private boolean forceEnabled;
    private int forcePercentage;
    private boolean resistanceEnabled;
    private int resistancePercentage;
    private boolean speedEnabled;
    private int speedPercentage;

    // UI settings
    private boolean scoreboardEnabled;
    private int scoreboardUpdateInterval;
    private boolean tablistEnabled;
    private int tablistUpdateInterval;
    private boolean actionbarEnabled;

    // Performance settings
    private int asyncThreads;
    private int chunkLoadThreads;
    private int saveInterval;

    public Settings(LeagueUHC plugin) {
        this.plugin = plugin;
        this.config = plugin.getConfig();
        loadSettings();
    }

    public static void load(FileConfiguration config) {

    }

    public void loadSettings() {
        // Game
        maxPlayers = config.getInt("game.max-players", 32);
        countdown = config.getInt("game.countdown", 10);
        pvpDelay = config.getInt("game.pvp-delay", 20);

        // Border
        borderInitialSize = config.getInt("game.border.initial-size", 1000);
        borderFinalSize = config.getInt("game.border.final-size", 100);
        borderShrinkDelay = config.getInt("game.border.shrink-delay", 600);
        borderShrinkDuration = config.getInt("game.border.shrink-duration", 300);

        // World
        worldName = config.getString("game.world.name", "uhc-world");
        worldType = config.getString("game.world.type", "normal");
        generateStructures = config.getBoolean("game.world.generate-structures", true);
        pregenRadius = config.getInt("game.world.pregen-radius", 500);

        // Effects
        forceEnabled = config.getBoolean("effects.force.enabled", true);
        forcePercentage = config.getInt("effects.force.percentage", 20);
        resistanceEnabled = config.getBoolean("effects.resistance.enabled", true);
        resistancePercentage = config.getInt("effects.resistance.percentage", 20);
        speedEnabled = config.getBoolean("effects.speed.enabled", true);
        speedPercentage = config.getInt("effects.speed.percentage", 20);

        // UI
        scoreboardEnabled = config.getBoolean("ui.scoreboard.enabled", true);
        scoreboardUpdateInterval = config.getInt("ui.scoreboard.update-interval", 2);
        tablistEnabled = config.getBoolean("ui.tablist.enabled", true);
        tablistUpdateInterval = config.getInt("ui.tablist.update-interval", 20);
        actionbarEnabled = config.getBoolean("ui.actionbar.enabled", true);

        // Performance
        asyncThreads = config.getInt("performance.async-threads", 4);
        chunkLoadThreads = config.getInt("performance.chunk-load-threads", 2);
        saveInterval = config.getInt("performance.save-interval", 6000);
    }

    public void reload() {
        plugin.reloadConfig();
        loadSettings();
    }
}