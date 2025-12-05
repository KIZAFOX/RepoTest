package fr.leagueuhc.uhc.listener.impl;

import fr.leagueuhc.uhc.LeagueUHC;

import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.mechanics.PvPManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class CombatListener implements Listener {

    private final LeagueUHC plugin;

    public CombatListener(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        if (!(event.getEntity() instanceof Player)) return;

        Player damager = (Player) event.getDamager();
        Player victim = (Player) event.getEntity();

        if (!PvPManager.getInstance().isEnabled()) {
            event.setCancelled(true);
            damager.sendMessage(Messages.get("game.pvp.disabled"));
        }
    }
}