package fr.leagueuhc.uhc.api.gadgets.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.api.gadgets.Gadget;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class RainbowWalkGadget implements Gadget, Listener {
    private final LeagueUHC plugin;
    private final Set<UUID> activePlayers = new HashSet<>();

    public RainbowWalkGadget(LeagueUHC plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @Override
    public String getName() {
        return "Rainbow Walk";
    }

    @Override
    public String getDescription() {
        return "Laisse des particules arc-en-ciel en marchant";
    }

    @Override
    public void onEnable(Player player) {
        activePlayers.add(player.getUniqueId());
    }

    @Override
    public void onDisable(Player player) {
        activePlayers.remove(player.getUniqueId());
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (!activePlayers.contains(player.getUniqueId())) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();

        if (from.getBlockX() == to.getBlockX() &&
                from.getBlockY() == to.getBlockY() &&
                from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        spawnRainbowParticles(player.getLocation());
    }

    private void spawnRainbowParticles(Location location) {
        new BukkitRunnable() {
            int ticks = 0;

            @Override
            public void run() {
                if (ticks++ >= 20) {
                    cancel();
                    return;
                }

                // Spawn colored particles
                location.getWorld().spigot().playEffect(
                        location.clone().add(0, 0.1, 0),
                        org.bukkit.Effect.COLOURED_DUST,
                        0,
                        1,
                        (float) Math.random(),
                        (float) Math.random(),
                        (float) Math.random(),
                        1.0f,
                        10,
                        50
                );
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    @Override
    public void cleanup() {
        activePlayers.clear();
    }
}