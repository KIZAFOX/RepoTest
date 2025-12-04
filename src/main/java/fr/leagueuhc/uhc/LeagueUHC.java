package fr.kiza.leagueuhc;

import com.zaxxer.hikari.HikariDataSource;
import fr.kiza.leagueuhc.api.champions.ChampionRegistry;
import fr.kiza.leagueuhc.api.gui.GUIManager;
import fr.kiza.leagueuhc.command.CommandManager;
import fr.kiza.leagueuhc.config.ConfigManager;
import fr.kiza.leagueuhc.database.DatabaseManager;
import fr.kiza.leagueuhc.game.GameManager;
import fr.kiza.leagueuhc.listener.ListenerManager;
import fr.kiza.leagueuhc.ui.scoreboard.ScoreboardManager;
import fr.kiza.leagueuhc.ui.tablist.TablistManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

/**
 * Main plugin class for LeagueUHC
 * Handles initialization and shutdown of all systems
 *
 * @author Manawan, KIZA
 * @version 2.0
 */
@Getter
public final class LeagueUHC extends JavaPlugin {

    private static LeagueUHC instance;

    // Core managers
    private ConfigManager configManager;
    private DatabaseManager databaseManager;
    private GameManager gameManager;
    private CommandManager commandManager;
    private ListenerManager listenerManager;

    // UI managers
    private ScoreboardManager scoreboardManager;
    private TablistManager tablistManager;
    private GUIManager guiManager;

    // Thread pool for async operations
    private ExecutorService executorService;

    // Plugin state
    private boolean initialized = false;

    @Override
    public void onLoad() {
        instance = this;
        getLogger().info("╔══════════════════════════════════╗");
        getLogger().info("║    LeagueUHC v2.0 - Loading     ║");
        getLogger().info("╚══════════════════════════════════╝");
    }

    @Override
    public void onEnable() {
        final long startTime = System.currentTimeMillis();

        try {
            // Phase 1: Core initialization
            initializeCore();

            // Phase 2: Database initialization
            initializeDatabase();

            // Phase 3: Game systems
            initializeGameSystems();

            // Phase 4: UI and listeners
            initializeUIAndListeners();

            // Phase 5: Commands
            initializeCommands();

            // Mark as initialized
            initialized = true;

            final long loadTime = System.currentTimeMillis() - startTime;
            getLogger().info("╔══════════════════════════════════╗");
            getLogger().info("║   LeagueUHC Successfully Loaded  ║");
            getLogger().info("║   Time: " + loadTime + "ms" + " ".repeat(Math.max(0, 24 - String.valueOf(loadTime).length())) + "║");
            getLogger().info("╚══════════════════════════════════╝");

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

        getLogger().info("╔══════════════════════════════════╗");
        getLogger().info("║   LeagueUHC Shutting Down...    ║");
        getLogger().info("╚══════════════════════════════════╝");

        try {
            // Phase 1: Stop game systems
            if (gameManager != null) {
                gameManager.shutdown();
            }

            // Phase 2: Close database connections
            if (databaseManager != null) {
                databaseManager.shutdown();
            }

            // Phase 3: Shutdown executor service
            shutdownExecutorService();

            // Phase 4: Cleanup UI
            if (scoreboardManager != null) {
                scoreboardManager.shutdown();
            }
            if (tablistManager != null) {
                tablistManager.shutdown();
            }

            getLogger().info("╔══════════════════════════════════╗");
            getLogger().info("║  LeagueUHC Successfully Disabled ║");
            getLogger().info("╚══════════════════════════════════╝");

        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "Error during shutdown!", e);
        }
    }

    /**
     * Initialize core systems (config, thread pool)
     */
    private void initializeCore() {
        getLogger().info("[1/5] Initializing core systems...");

        // Thread pool for async operations
        final int threads = Runtime.getRuntime().availableProcessors();
        executorService = Executors.newFixedThreadPool(threads, r -> {
            Thread thread = new Thread(r);
            thread.setName("LeagueUHC-Async-" + thread.getId());
            thread.setDaemon(true);
            return thread;
        });

        // Config manager
        configManager = new ConfigManager(this);
        configManager.loadConfigs();

        getLogger().info("✓ Core systems initialized");
    }

    /**
     * Initialize database connection and migrations
     */
    private void initializeDatabase() {
        getLogger().info("[2/5] Initializing database...");

        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        // Run migrations
        databaseManager.runMigrations();

        getLogger().info("✓ Database initialized");
    }

    /**
     * Initialize game systems (champions, scenarios, world, etc.)
     */
    private void initializeGameSystems() {
        getLogger().info("[3/5] Initializing game systems...");

        // Register champions
        ChampionRegistry.initialize("fr.kiza.leagueuhc.api.champions.impl");
        getLogger().info("  → Registered " + ChampionRegistry.getChampionCount() + " champions");

        // Initialize game manager
        gameManager = new GameManager(this);
        gameManager.initialize();

        getLogger().info("✓ Game systems initialized");
    }

    /**
     * Initialize UI and event listeners
     */
    private void initializeUIAndListeners() {
        getLogger().info("[4/5] Initializing UI and listeners...");

        // GUI manager
        guiManager = new GUIManager(this);

        // Scoreboard manager
        scoreboardManager = new ScoreboardManager(this);
        scoreboardManager.initialize();

        // Tablist manager
        tablistManager = new TablistManager(this);
        tablistManager.initialize();

        // Listeners
        listenerManager = new ListenerManager(this);
        listenerManager.registerListeners();

        getLogger().info("✓ UI and listeners initialized");
    }

    /**
     * Initialize command system
     */
    private void initializeCommands() {
        getLogger().info("[5/5] Initializing commands...");

        commandManager = new CommandManager(this);
        commandManager.registerCommands();

        getLogger().info("✓ Commands initialized");
    }

    /**
     * Shutdown executor service gracefully
     */
    private void shutdownExecutorService() {
        if (executorService == null || executorService.isShutdown()) {
            return;
        }

        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    getLogger().warning("Executor service did not terminate");
                }
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Execute a task asynchronously
     */
    public void executeAsync(Runnable task) {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.execute(task);
        }
    }

    /**
     * Get the plugin instance
     */
    public static LeagueUHC getInstance() {
        return instance;
    }

    /**
     * Check if plugin is fully initialized
     */
    public boolean isInitialized() {
        return initialized;
    }
}