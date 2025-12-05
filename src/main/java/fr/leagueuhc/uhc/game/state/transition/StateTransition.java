package fr.leagueuhc.uhc.game.state.transition;

import fr.leagueuhc.uhc.game.context.GameContext;
import lombok.Getter;

import java.util.function.Predicate;

@Getter
public class StateTransition {

    private final String fromState;
    private final String toState;
    private final Predicate<GameContext> condition;

    public StateTransition(String fromState, String toState, Predicate<GameContext> condition) {
        this.fromState = fromState;
        this.toState = toState;
        this.condition = condition;
    }

    public boolean canTransition(GameContext context) {
        try {
            return condition.test(context);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'évaluation de la transition " +
                    fromState + " → " + toState + ": " + e.getMessage());
            return false;
        }
    }
}