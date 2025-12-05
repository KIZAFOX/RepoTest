package fr.leagueuhc.uhc.game.state.impl;

import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.MovementFreezeEvent;
import fr.leagueuhc.uhc.game.state.GameState;
import fr.leagueuhc.uhc.game.state.IGameState;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Sound;

public class StartingState implements IGameState {
    private final GameManager gameManager;
    private long elapsedTime = 0;

    public StartingState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public String getName() {
        return GameState.STARTING.getName();
    }

    @Override
    public void onEnter(GameContext context) {
        elapsedTime = 0;

        broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "=== DÉMARRAGE ===");
        broadcast(ChatColor.YELLOW + "Début dans " + ChatColor.RED + context.getCountdown() + "s");

        Bukkit.getOnlinePlayers().forEach(p -> {
            p.getInventory().clear();
            p.playSound(p.getLocation(), Sound.NOTE_PLING, 1.0f, 1.0f);
        });
    }

    @Override
    public void onExit(GameContext context) {
        // Nothing
    }

    @Override
    public void update(GameContext context, long deltaTime) {
        elapsedTime += deltaTime;

        if (elapsedTime >= 1000) {
            elapsedTime = 0;
            context.decrementCountdown();

            int countdown = context.getCountdown();
            if (countdown > 0) {
                if (countdown <= 5) {
                    GameEventBus.getInstance().publish(new MovementFreezeEvent(true));
                    Bukkit.getOnlinePlayers().forEach(p -> {
                        p.playSound(p.getLocation(), Sound.NOTE_PLING, 1.0f, 1.5f);
                        p.sendMessage(ChatColor.RED + "" + ChatColor.BOLD + countdown + "...");
                    });
                } else if (countdown == 10) {
                    broadcast(ChatColor.YELLOW + "Démarrage dans " + ChatColor.RED + "10s");
                }
            }
        }
    }

    private void broadcast(String message) {
        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));
    }
}