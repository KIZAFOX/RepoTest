package fr.leagueuhc.uhc.game;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.mechanics.EffectsManager;
import fr.leagueuhc.uhc.game.mechanics.GameTimerManager;
import fr.leagueuhc.uhc.game.mechanics.MovementFreezeManager;
import fr.leagueuhc.uhc.game.mechanics.PvPManager;
import fr.leagueuhc.uhc.game.player.GamePlayerManager;
import fr.leagueuhc.uhc.game.scenario.ScenarioManager;
import fr.leagueuhc.uhc.game.world.WorldManager;

import lombok.Getter;

@Getter
public class GameManager {

    private final LeagueUHC plugin;

    private GameEngine gameEngine;

    private GameContext gameContext;

    private EffectsManager effectsManager;
    private GameTimerManager timerManager;
    private MovementFreezeManager movementFreezeManager;
    private PvPManager pvpManager;

    private GamePlayerManager playerManager;
    private ScenarioManager scenarioManager;
    private WorldManager worldManager;

    public GameManager(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        this.gameContext = new GameContext();

        initializeMechanics();

        initializeSystems();

        this.gameEngine = new GameEngine(plugin, this);
        this.gameEngine.start();

        plugin.getLogger().info("  → Game engine started");
    }

    private void initializeMechanics() {
        this.effectsManager = new EffectsManager(plugin, gameContext);
        this.timerManager = GameTimerManager.getInstance();
        this.movementFreezeManager = new MovementFreezeManager();
        this.pvpManager = PvPManager.getInstance();

        plugin.getLogger().info("  → Game mechanics initialized");
    }

    private void initializeSystems() {
        this.playerManager = new GamePlayerManager(plugin);
        this.scenarioManager = new ScenarioManager(plugin, gameContext);
        this.worldManager = new WorldManager(plugin);

        plugin.getLogger().info("  → Game systems initialized");
    }

    public void shutdown() {
        if (gameEngine != null) {
            gameEngine.stop();
        }

        if (effectsManager != null) {
            effectsManager.stopEffectTask();
        }

        if (timerManager != null) {
            timerManager.stop();
        }

        if (worldManager != null) {
            worldManager.cleanup();
        }

        plugin.getLogger().info("  → Game systems stopped");
    }

    public String getCurrentState() {
        return gameEngine != null ? gameEngine.getCurrentState() : "NONE";
    }

    public boolean isGameActive() {
        String state = getCurrentState();
        return "STARTING".equals(state) || "PLAYING".equals(state);
    }

    public boolean canJoin() {
        return "IDLE".equals(getCurrentState());
    }
}