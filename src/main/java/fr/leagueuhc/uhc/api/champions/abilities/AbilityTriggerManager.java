package fr.leagueuhc.uhc.api.champions.abilities;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.game.player.GamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerInteractEvent;

public class AbilityTriggerManager implements Listener {
    private final LeagueUHC plugin;

    public AbilityTriggerManager(LeagueUHC plugin) {
        this.plugin = plugin;
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        GamePlayer gamePlayer = plugin.getGameManager().getPlayerManager().getGamePlayer(player.getUniqueId());

        if (gamePlayer == null || gamePlayer.getChampion() == null) {
            return;
        }

        Action action = event.getAction();

        gamePlayer.getChampion().getAbilities().forEach(ability -> {
            if ((action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK)
                    && ability.getTriggerType() == Ability.TriggerType.RIGHT_CLICK_ITEM) {

                if (!AbilityCooldown.isOnCooldown(player.getUniqueId(), ability.getName())) {
                    ability.execute(gamePlayer, new AbilityContext(event));
                    AbilityCooldown.setCooldown(player.getUniqueId(), ability.getName(), ability.getCooldownTicks());
                    event.setCancelled(true);
                } else {
                    long remaining = AbilityCooldown.getRemaining(player.getUniqueId(), ability.getName());
                    player.sendMessage("§c⏳ Cooldown: " + (remaining / 1000) + "s");
                }
            }
        });
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        GamePlayer gamePlayer = plugin.getGameManager().getPlayerManager().getGamePlayer(player.getUniqueId());

        if (gamePlayer == null || gamePlayer.getChampion() == null) {
            return;
        }

        gamePlayer.getChampion().getAbilities().forEach(ability -> {
            if (ability.getTriggerType() == Ability.TriggerType.BLOCK_PLACE) {
                if (!AbilityCooldown.isOnCooldown(player.getUniqueId(), ability.getName())) {
                    ability.execute(gamePlayer, new AbilityContext(event));
                    AbilityCooldown.setCooldown(player.getUniqueId(), ability.getName(), ability.getCooldownTicks());
                }
            }
        });
    }

    @EventHandler
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity().getShooter() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity().getShooter();
        GamePlayer gamePlayer = plugin.getGameManager().getPlayerManager().getGamePlayer(player.getUniqueId());

        if (gamePlayer == null || gamePlayer.getChampion() == null) {
            return;
        }

        gamePlayer.getChampion().getAbilities().forEach(ability -> {
            if (ability.getTriggerType() == Ability.TriggerType.PROJECTILE_LAUNCH) {
                if (!AbilityCooldown.isOnCooldown(player.getUniqueId(), ability.getName())) {
                    ability.execute(gamePlayer, new AbilityContext(event));
                    AbilityCooldown.setCooldown(player.getUniqueId(), ability.getName(), ability.getCooldownTicks());
                }
            }
        });
    }
}