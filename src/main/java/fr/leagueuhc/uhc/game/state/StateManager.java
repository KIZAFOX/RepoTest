package fr.leagueuhc.uhc.game.state;

import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.state.impl.*;
import fr.leagueuhc.uhc.game.state.transition.StateTransition;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StateManager {
    private final GameManager gameManager;
    private final Map<String, IGameState> states = new HashMap<>();
    private final List<StateTransition> transitions = new ArrayList<>();
    @Getter private IGameState currentState;

    public StateManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public void initialize() {
        // Register all states
        registerState(new IdleState(gameManager));
        registerState(new StartingState(gameManager));
        registerState(new PlayingState(gameManager));
        registerState(new EndingState(gameManager));
        registerState(new FinishedState(gameManager));

        // Setup transitions
        setupTransitions();
    }

    private void setupTransitions() {
        GameContext ctx = gameManager.getGameContext();

        // IDLE -> STARTING
        addTransition(GameState.IDLE, GameState.STARTING,
                c -> c.getData("hostStarted", false));

        // STARTING -> PLAYING
        addTransition(GameState.STARTING, GameState.PLAYING,
                c -> c.getCountdown() <= 0);

        // PLAYING -> ENDING
        addTransition(GameState.PLAYING, GameState.ENDING,
                c -> c.getData("gameEnded", false));

        // ENDING -> FINISHED
        addTransition(GameState.ENDING, GameState.FINISHED,
                c -> {
                    Long endTime = c.getData("endingStartTime", 0L);
                    return endTime + 5000 < System.currentTimeMillis();
                });

        // FINISHED -> IDLE (auto reset after 10s)
        addTransition(GameState.FINISHED, GameState.IDLE,
                c -> {
                    Long finishedTime = c.getData("finishedTime", 0L);
                    return finishedTime > 0 && System.currentTimeMillis() - finishedTime >= 10000;
                });
    }

    private void addTransition(GameState from, GameState to, StateTransition.Condition condition) {
        transitions.add(new StateTransition(from.getName(), to.getName(), condition));
    }

    public void registerState(IGameState state) {
        states.put(state.getName(), state);
    }

    public void changeState(String stateName) {
        IGameState newState = states.get(stateName);
        if (newState == null) {
            throw new IllegalArgumentException("Unknown state: " + stateName);
        }

        if (currentState != null) {
            currentState.onExit(gameManager.getGameContext());
        }

        currentState = newState;
        currentState.onEnter(gameManager.getGameContext());
    }

    public void update(long deltaTime) {
        if (currentState == null) return;

        checkTransitions();
        currentState.update(gameManager.getGameContext(), deltaTime);
    }

    private void checkTransitions() {
        if (currentState == null) return;

        for (StateTransition transition : transitions) {
            if (transition.getFromState().equals(currentState.getName())) {
                if (transition.canTransition(gameManager.getGameContext())) {
                    changeState(transition.getToState());
                    break;
                }
            }
        }
    }
}