package fr.leagueuhc.uhc;

import fr.leagueuhc.uhc.api.champions.ChampionRegistry;
import fr.leagueuhc.uhc.api.gui.GUIManager;
import fr.leagueuhc.uhc.command.CommandManager;
import fr.leagueuhc.uhc.config.ConfigManager;

import fr.leagueuhc.uhc.config.Settings;
import fr.leagueuhc.uhc.database.DatabaseManager;
import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.listener.ListenerManager;
import fr.leagueuhc.uhc.ui.scoreboard.ScoreboardManager;
import fr.leagueuhc.uhc.ui.tablist.TablistManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

@Getter
public final class LeagueUHC extends JavaPlugin {


    @Getter
    private static LeagueUHC instance;

    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private GameManager gameManager;
    private CommandManager commandManager;
    private ListenerManager listenerManager;
    private ScoreboardManager scoreboardManager;
    private TablistManager tablistManager;
    private GUIManager guiManager;

    private ExecutorService executorService;

    private boolean initialized = false;
    private long startupTime;

    @Override
    public void onLoad() {
        instance = this;
        startupTime = System.currentTimeMillis();

        getLogger().info("╔════════════════════════════════════════════════════════════╗");
        getLogger().info("║              LeagueUHC v1.0.0 - Loading                    ║");
        getLogger().info("║             Architecture professionnelle                   ║");
        getLogger().info("╚════════════════════════════════════════════════════════════╝");
    }

    @Override
    public void onEnable() {
        try {
            initializeCore();

            initializeDatabase();

            initializeGameSystems();

            initializeUIAndListeners();

            initializeCommands();

            initialized = true;

            final long loadTime = System.currentTimeMillis() - startupTime;
            getLogger().info("╔══════════════════════════════════════════════════════════╗");
            getLogger().info("║       LeagueUHC Successfully Loaded                      ║");
            getLogger().info("║       Load Time: " + loadTime + "ms" + " " + Math.max(0, 38 - String.valueOf(loadTime).length()) + "║");
            getLogger().info("╚══════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Failed to initialize LeagueUHC!", e);
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    @Override
    public void onDisable() {
        if (!initialized) {
            return;
        }

        getLogger().info("╔══════════════════════════════════════════════════════════╗");
        getLogger().info("║          LeagueUHC Shutting Down...                      ║");
        getLogger().info("╚══════════════════════════════════════════════════════════╝");

        try {
            if (gameManager != null) {
                getLogger().info("  → Shutting down game engine...");
                gameManager.shutdown();
            }

            if (databaseManager != null) {
                getLogger().info("  → Closing database connections...");
                databaseManager.shutdown();
            }

            shutdownExecutorService();

            if (scoreboardManager != null) {
                scoreboardManager.shutdown();
            }
            if (tablistManager != null) {
                tablistManager.shutdown();
            }

            getLogger().info("╔══════════════════════════════════════════════════════════╗");
            getLogger().info("║      LeagueUHC Successfully Disabled                     ║");
            getLogger().info("╚══════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Error during shutdown!", e);
        }
    }

    // ═══════════════════════════════════════════════════════════
    //                MÉTHODES D'INITIALISATION
    // ═══════════════════════════════════════════════════════════

    /**
     * Phase 1: Initialise les systèmes core (config, thread pool)
     */
    private void initializeCore() {
        getLogger().info("[1/5] Initializing core systems...");

        final int threadPoolSize = Settings.PERFORMANCE_THREAD_POOL_SIZE;
        final int threads = threadPoolSize == 0 ? Runtime.getRuntime().availableProcessors() : threadPoolSize;

        executorService = Executors.newFixedThreadPool(threads, r -> {
            Thread thread = new Thread(r);
            thread.setName("LeagueUHC-Async-" + thread.getId());
            thread.setDaemon(true);
            thread.setUncaughtExceptionHandler((t, e) ->
                    getLogger().log(Level.SEVERE, "Uncaught exception in thread " + t.getName(), e)
            );
            return thread;
        });

        getLogger().info("  → Thread pool created with " + threads + " threads");

        configManager = new ConfigManager(this);
        configManager.loadConfigs();

        getLogger().info("✓ Core systems initialized");
    }

    private void initializeDatabase() {
        getLogger().info("[2/5] Initializing database...");

        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        // Exécuter les migrations
        if (Settings.DATABASE_MIGRATIONS_ENABLED) {
            databaseManager.runMigrations();
        }

        getLogger().info("✓ Database initialized (" + Settings.DATABASE_TYPE + ")");
    }

    private void initializeGameSystems() {
        getLogger().info("[3/5] Initializing game systems...");

        ChampionRegistry.initialize("fr.kiza.leagueuhc.api.champions.impl");
        getLogger().info("  → Registered " + ChampionRegistry.getChampionCount() + " champions");

        gameManager = new GameManager(this);
        gameManager.initialize();

        getLogger().info("✓ Game systems initialized");
    }

    private void initializeUIAndListeners() {
        getLogger().info("[4/5] Initializing UI and listeners...");

        guiManager = new GUIManager(this);

        if (Settings.UI_SCOREBOARD_ENABLED) {
            scoreboardManager = new ScoreboardManager(this);
            scoreboardManager.initialize();
            getLogger().info("  → Scoreboard enabled");
        }

        if (Settings.UI_TABLIST_ENABLED) {
            tablistManager = new TablistManager(this);
            tablistManager.initialize();
            getLogger().info("  → Tablist enabled");
        }

        listenerManager = new ListenerManager(this);
        listenerManager.registerListeners();
        getLogger().info("  → Event listeners registered");

        getLogger().info("✓ UI and listeners initialized");
    }

    private void initializeCommands() {
        getLogger().info("[5/5] Initializing commands...");

        commandManager = new CommandManager(this);
        commandManager.registerCommands();

        getLogger().info("✓ Commands initialized");
    }

    private void shutdownExecutorService() {
        if (executorService == null || executorService.isShutdown()) {
            return;
        }

        getLogger().info("  → Shutting down executor service...");
        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                getLogger().warning("  → Executor service didn't terminate gracefully, forcing shutdown");
                executorService.shutdownNow();

                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    getLogger().severe("  → Executor service did not terminate!");
                }
            }
        } catch (InterruptedException e) {
            getLogger().warning("  → Executor service shutdown interrupted");
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    public void executeAsync(Runnable task) {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.execute(() -> {
                try {
                    task.run();
                } catch (Exception e) {
                    getLogger().log(Level.SEVERE, "Error in async task", e);
                }
            });
        } else {
            getLogger().warning("Attempted to execute async task while executor is shutdown");
        }
    }

    public long getUptime() {
        return System.currentTimeMillis() - startupTime;
    }
}