package fr.leagueuhc.uhc.game.mechanics;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Settings;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.state.GameState;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

@Getter
public class EffectsManager implements Listener {

    private final LeagueUHC plugin;
    private final GameContext context;
    private BukkitRunnable effectTask;

    public EffectsManager(LeagueUHC plugin, GameContext context) {
        this.plugin = plugin;
        this.context = context;

        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private boolean isInGame() {
        String currentState = plugin.getGameManager().getCurrentState();
        return GameState.PLAYING.getName().equals(currentState);
    }

    public void startEffectTask() {
        if (effectTask != null) {
            effectTask.cancel();
        }

        effectTask = new BukkitRunnable() {
            @Override
            public void run() {
                if (isInGame()) {
                    applyEffectsToAllPlayers();
                }
            }
        };

        long updateRate = Settings.PERFORMANCE_EFFECTS_UPDATE_RATE;
        effectTask.runTaskTimer(plugin, 0L, updateRate);
    }

    public void stopEffectTask() {
        if (effectTask != null) {
            effectTask.cancel();
            effectTask = null;
        }
    }

    public void applyEffectsToAllPlayers() {
        if (!isInGame()) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            applyEffectsToPlayer(player);
        }
    }

    public void applyEffectsToPlayer(Player player) {
        if (!isInGame()) return;

        if (context.isEffectActive(PotionEffectType.INCREASE_DAMAGE)) {
            applyEffect(player, PotionEffectType.INCREASE_DAMAGE);
        }

        if (context.isEffectActive(PotionEffectType.DAMAGE_RESISTANCE)) {
            applyEffect(player, PotionEffectType.DAMAGE_RESISTANCE);
        }

        if (context.isEffectActive(PotionEffectType.SPEED)) {
            applyEffect(player, PotionEffectType.SPEED);
        }
    }

    private void applyEffect(Player player, PotionEffectType type) {
        int percentage = context.getEffectPercentage(type);

        if (percentage < 20) {
            player.removePotionEffect(type);
            return;
        }

        int level = calculateEffectLevel(percentage);

        PotionEffect effect = new PotionEffect(
                type,
                999999,
                level,
                false,
                false
        );

        player.addPotionEffect(effect, true);
    }

    private int calculateEffectLevel(int percentage) {
        if (percentage <= 20) return 0;
        if (percentage <= 40) return 1;
        if (percentage <= 60) return 2;
        if (percentage <= 80) return 3;
        return 4;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!isInGame()) return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (isInGame() && event.getPlayer().isOnline()) {
                    applyEffectsToPlayer(event.getPlayer());
                }
            }
        }.runTaskLater(plugin, 20L);
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!isInGame()) return;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (isInGame() && event.getPlayer().isOnline()) {
                    applyEffectsToPlayer(event.getPlayer());
                }
            }
        }.runTaskLater(plugin, 5L);
    }

    public void removeAllEffects(Player player) {
        player.removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
        player.removePotionEffect(PotionEffectType.DAMAGE_RESISTANCE);
        player.removePotionEffect(PotionEffectType.SPEED);
    }

    public void refreshEffects() {
        if (!isInGame()) return;

        for (Player player : Bukkit.getOnlinePlayers()) {
            removeAllEffects(player);
            applyEffectsToPlayer(player);
        }
    }

    public int getCurrentPercentage(PotionEffectType type) {
        return context.getEffectPercentage(type);
    }

    public int getCurrentLevel(PotionEffectType type) {
        int percentage = getCurrentPercentage(type);
        return calculateEffectLevel(percentage);
    }
}