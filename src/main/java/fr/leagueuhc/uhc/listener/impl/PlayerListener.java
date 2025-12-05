package fr.leagueuhc.uhc.listener.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.mechanics.MovementFreezeManager;
import fr.leagueuhc.uhc.game.state.GameState;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;

public class PlayerListener implements Listener {

    private final LeagueUHC plugin;

    public PlayerListener(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.setJoinMessage(null);

        Player player = event.getPlayer();
        GameContext context = plugin.getGameManager().getGameContext();
        String state = plugin.getGameManager().getCurrentState();

        Bukkit.broadcastMessage(Messages.get("connection.join", "player", player.getName()));

        if (GameState.IDLE.getName().equals(state)) {
            context.addPlayer(player.getUniqueId());
        } else if (GameState.STARTING.getName().equals(state)) {
            player.sendMessage(Messages.get("game.spectator.starting"));
            player.setGameMode(GameMode.SPECTATOR);
        } else if (GameState.PLAYING.getName().equals(state)) {
            player.sendMessage(Messages.get("game.spectator.already-started"));
            player.setGameMode(GameMode.SPECTATOR);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);

        Player player = event.getPlayer();
        GameContext context = plugin.getGameManager().getGameContext();
        String state = plugin.getGameManager().getCurrentState();

        Bukkit.broadcastMessage(Messages.get("connection.quit", "player", player.getName()));

        if (GameState.PLAYING.getName().equals(state)) {
            if (context.getAlivePlayers().contains(player.getUniqueId())) {
                context.setPlayerAlive(player.getUniqueId(), false);
                Bukkit.broadcastMessage(Messages.getPlayerDeath(player.getName()) + " §7(déconnexion)");
            }
        }

        context.removePlayer(player.getUniqueId());
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (MovementFreezeManager.getInstance().isFrozen()) {
            Player player = event.getPlayer();
            Location frozenLoc = MovementFreezeManager.getInstance().getFrozenLocation(player);

            if (frozenLoc == null) {
                frozenLoc = player.getLocation().clone();
                MovementFreezeManager.getInstance().setFrozenLocation(player, frozenLoc);
            }

            Location from = event.getFrom();
            Location to = event.getTo();

            if (from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ()) {
                Location newLoc = frozenLoc.clone();
                newLoc.setYaw(to.getYaw());
                newLoc.setPitch(to.getPitch());
                event.setTo(newLoc);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Player killer = player.getKiller();
        GameContext context = plugin.getGameManager().getGameContext();
        String state = plugin.getGameManager().getCurrentState();

        if (killer != null) {
            event.setDeathMessage(Messages.getPlayerKilledBy(player.getName(), killer.getName()));
        } else {
            event.setDeathMessage(Messages.getPlayerDeath(player.getName()));
        }

        if (GameState.PLAYING.getName().equals(state)) {
            context.setPlayerAlive(player.getUniqueId(), false);

            Bukkit.getScheduler().runTaskLater(plugin, () -> {
                if (player.isOnline()) {
                    player.spigot().respawn();

                    Bukkit.getScheduler().runTaskLater(plugin, () -> {
                        if (player.isOnline()) {
                            player.setGameMode(GameMode.SPECTATOR);
                            player.sendMessage(Messages.get("game.death.spectator"));
                        }
                    }, 2L);
                }
            }, 20L);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        String state = plugin.getGameManager().getCurrentState();

        if (!GameState.PLAYING.getName().equals(state)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        String state = plugin.getGameManager().getCurrentState();

        if (!GameState.PLAYING.getName().equals(state)) {
            event.setCancelled(true);
        }
    }
}