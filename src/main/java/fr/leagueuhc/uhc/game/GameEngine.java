package fr.leagueuhc.uhc.game;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Settings;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.state.GameState;
import fr.leagueuhc.uhc.game.state.StateManager;
import fr.leagueuhc.uhc.game.state.impl.*;
import fr.leagueuhc.uhc.game.state.transition.StateTransition;
import lombok.Getter;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
public class GameEngine extends BukkitRunnable {

    private final LeagueUHC plugin;
    private final GameManager gameManager;
    private final StateManager stateManager;
    private final GameContext context;

    private long lastUpdate;
    private boolean isRunning;

    public GameEngine(LeagueUHC plugin, GameManager gameManager) {
        this.plugin = plugin;
        this.gameManager = gameManager;
        this.stateManager = new StateManager();
        this.context = gameManager.getGameContext();

        this.lastUpdate = System.currentTimeMillis();
        this.isRunning = false;

        initializeStates();
        setupTransitions();
    }

    @Override
    public void run() {
        if (!isRunning) return;

        long currentTime = System.currentTimeMillis();
        long deltaTime = currentTime - lastUpdate;
        lastUpdate = currentTime;

        stateManager.update(context, deltaTime);
    }

    public void start() {
        if (isRunning) return;

        isRunning = true;
        stateManager.changeState(GameState.IDLE.getName(), context);

        runTaskTimer(plugin, 0L, Settings.PERFORMANCE_GAME_UPDATE_RATE);

        if (Settings.DEBUG_ENABLED) {
            plugin.getLogger().info("Game engine started");
        }
    }

    public void stop() {
        isRunning = false;
        cancel();

        if (Settings.DEBUG_ENABLED) {
            plugin.getLogger().info("Game engine stopped");
        }
    }

    private void initializeStates() {
        stateManager.registerState(new IdleState(plugin));
        stateManager.registerState(new StartingState(plugin));
        stateManager.registerState(new PlayingState(plugin));
        stateManager.registerState(new EndingState(plugin));
        stateManager.registerState(new FinishedState(plugin));
    }

    private void setupTransitions() {
        // IDLE -> STARTING
        stateManager.registerTransition(new StateTransition(
                GameState.IDLE.getName(),
                GameState.STARTING.getName(),
                ctx -> ctx.getData("hostStarted", false)
        ));

        // STARTING -> PLAYING
        stateManager.registerTransition(new StateTransition(
                GameState.STARTING.getName(),
                GameState.PLAYING.getName(),
                ctx -> ctx.getCountdown() <= 0
        ));

        // PLAYING -> ENDING
        stateManager.registerTransition(new StateTransition(
                GameState.PLAYING.getName(),
                GameState.ENDING.getName(),
                ctx -> ctx.getData("gameEnded", false)
        ));

        // ENDING -> FINISHED
        stateManager.registerTransition(new StateTransition(
                GameState.ENDING.getName(),
                GameState.FINISHED.getName(),
                ctx -> {
                    Long endingStartTime = ctx.getData("endingStartTime", 0L);
                    return endingStartTime + 5000 < System.currentTimeMillis();
                }
        ));

        // FINISHED -> IDLE (auto-reset après 10s)
        stateManager.registerTransition(new StateTransition(
                GameState.FINISHED.getName(),
                GameState.IDLE.getName(),
                ctx -> {
                    Long finishedTime = ctx.getData("finishedTime", 0L);
                    return finishedTime > 0 && System.currentTimeMillis() - finishedTime >= 10000;
                }
        ));
    }

    public String getCurrentState() {
        return stateManager.getCurrentStateName();
    }

    public void forceStateChange(String stateName) {
        stateManager.changeState(stateName, context);
    }
}