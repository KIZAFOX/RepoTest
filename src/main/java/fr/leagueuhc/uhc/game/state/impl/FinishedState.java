package fr.leagueuhc.uhc.game.state.impl;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.state.BaseGameState;
import fr.leagueuhc.uhc.game.state.GameState;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class FinishedState extends BaseGameState {

    public FinishedState(LeagueUHC plugin) {
        super(GameState.FINISHED.getName(), plugin);
    }

    @Override
    public void onEnter(GameContext context) {
        long entryTime = System.currentTimeMillis();
        context.setData("finishedTime", entryTime);

        Bukkit.getWhitelistedPlayers().forEach(player -> player.setWhitelisted(false));
        Bukkit.reloadWhitelist();

        Bukkit.getOnlinePlayers().forEach(this::sendPlayerToHub);

        new BukkitRunnable() {
            @Override
            public void run() {
                plugin.getLogger().info("Shutting down server...");

                new BukkitRunnable() {
                    @Override
                    public void run() {
                        Bukkit.shutdown();
                    }
                }.runTaskLater(plugin, 100L);
            }
        }.runTaskLater(plugin, 100L);

        logStateChange(GameState.ENDING.getName(), GameState.FINISHED.getName());
        plugin.getLogger().info("Game state: FINISHED - Redirecting players and shutting down");
    }

    @Override
    public void onExit(GameContext context) { }

    @Override
    public void update(GameContext context, long deltaTime) { }

    private void sendPlayerToHub(Player player) {
        try {
            ByteArrayDataOutput out = ByteStreams.newDataOutput();
            out.writeUTF("Connect");
            out.writeUTF("hub");

            player.sendPluginMessage(plugin, "BungeeCord", out.toByteArray());
            player.sendMessage(Messages.get("game.ending.redirect"));

            plugin.getLogger().info("Sent " + player.getName() + " to hub");
        } catch (Exception e) {
            plugin.getLogger().warning("Failed to send " + player.getName() + " to hub: " + e.getMessage());

            // Fallback: kick le joueur
            player.kickPlayer(Messages.get("game.ending.redirect"));
        }
    }
}