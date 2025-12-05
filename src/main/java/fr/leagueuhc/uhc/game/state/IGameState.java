package fr.leagueuhc.uhc.game.state;


import fr.leagueuhc.uhc.game.context.GameContext;

public interface IGameState {
    String getName();
    void onEnter(GameContext context);
    void onExit(GameContext context);
    void update(GameContext context, long deltaTime);
}