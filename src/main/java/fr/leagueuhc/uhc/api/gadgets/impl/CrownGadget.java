package fr.leagueuhc.uhc.api.gadgets.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.api.gadgets.Gadget;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CrownGadget implements Gadget {
    private final LeagueUHC plugin;
    private final Map<UUID, ArmorStand> crowns = new HashMap<>();
    private final Map<UUID, BukkitTask> tasks = new HashMap<>();

    public CrownGadget(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    @Override
    public String getName() {
        return "Crown";
    }

    @Override
    public String getDescription() {
        return "Affiche une couronne dorée au-dessus de la tête";
    }

    @Override
    public void onEnable(Player player) {
        Location loc = player.getLocation().add(0, 2.5, 0);
        ArmorStand crown = player.getWorld().spawn(loc, ArmorStand.class);

        crown.setVisible(false);
        crown.setGravity(false);
        crown.setCustomName(ChatColor.GOLD + "♔");
        crown.setCustomNameVisible(true);
        crown.setSmall(true);
        crown.setMarker(true);

        crowns.put(player.getUniqueId(), crown);

        // Update crown position
        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || crown.isDead()) {
                    cancel();
                    return;
                }

                Location newLoc = player.getLocation().add(0, 2.5, 0);
                crown.teleport(newLoc);
            }
        }.runTaskTimer(plugin, 0L, 1L);

        tasks.put(player.getUniqueId(), task);
    }

    @Override
    public void onDisable(Player player) {
        ArmorStand crown = crowns.remove(player.getUniqueId());
        if (crown != null && !crown.isDead()) {
            crown.remove();
        }

        BukkitTask task = tasks.remove(player.getUniqueId());
        if (task != null) {
            task.cancel();
        }
    }

    @Override
    public void cleanup() {
        crowns.values().forEach(crown -> {
            if (!crown.isDead()) crown.remove();
        });
        tasks.values().forEach(BukkitTask::cancel);
        crowns.clear();
        tasks.clear();
    }
}
