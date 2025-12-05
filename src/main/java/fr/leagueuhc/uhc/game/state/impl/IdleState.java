package fr.leagueuhc.uhc.game.state.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.mechanics.PvPManager;
import fr.leagueuhc.uhc.game.state.BaseGameState;
import fr.leagueuhc.uhc.game.state.GameState;
import fr.leagueuhc.uhc.util.ItemBuilder;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;

import java.util.Collections;

/**
 * État IDLE - En attente de lancement de la partie
 */
public class IdleState extends BaseGameState {

    public IdleState(LeagueUHC plugin) {
        super(GameState.IDLE.getName(), plugin);
    }

    @Override
    public void onEnter(GameContext context) {
        context.reset();

        // Désactiver le PvP
        PvPManager.getInstance().setEnabled(false);

        Bukkit.getOnlinePlayers().forEach(player -> setupPlayer(player, context));

        logStateChange("?", GameState.IDLE.getName());

        plugin.getLogger().info("Game state: IDLE - Waiting for game start");
    }

    @Override
    public void onExit(GameContext context) {
        broadcast(Messages.get("game.starting.broadcast"));

        context.setData("hostStarted", false);
    }

    @Override
    public void update(GameContext context, long deltaTime) { }

    private void setupPlayer(Player player, GameContext context) {
        context.addPlayer(player.getUniqueId());

        player.setGameMode(GameMode.ADVENTURE);
        player.setHealth(20.0);
        player.setFoodLevel(20);
        player.setLevel(0);
        player.setExp(0);
        player.setWalkSpeed(0.2F);
        player.setFlySpeed(0.15F);
        player.setAllowFlight(true);
        player.setFlying(true);

        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        if (player.isOp()) {
            player.getInventory().setItem(8,
                    new ItemBuilder(Material.REDSTONE_TORCH_ON)
                            .setName("§c§lSettings")
                            .setLore(Collections.singletonList("§7Clic droit pour ouvrir"))
                            .toItemStack()
            );
        }

        if (!Bukkit.getWorlds().isEmpty()) {
            player.teleport(Bukkit.getWorlds().get(0).getSpawnLocation().add(0, 1, 0));
        }
    }
}