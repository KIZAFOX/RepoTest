package fr.leagueuhc.uhc.game.state.impl;

import fr.leagueuhc.uhc.api.champions.ChampionAssignment;
import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.game.context.GameContext;
import fr.leagueuhc.uhc.game.event.GameEventBus;
import fr.leagueuhc.uhc.game.event.events.MovementFreezeEvent;
import fr.leagueuhc.uhc.game.state.GameState;
import fr.leagueuhc.uhc.game.state.IGameState;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.stream.Collectors;

public class PlayingState implements IGameState {
    private final GameManager gameManager;

    public PlayingState(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    @Override
    public String getName() {
        return GameState.PLAYING.getName();
    }

    @Override
    public void onEnter(GameContext context) {
        // Start game tracking
        gameManager.onGameStart();

        // Start game mechanics
        gameManager.getTimerManager().start();
        gameManager.getEffectsManager().startEffectTask();

        // Teleport players
        teleportPlayers(context);

        broadcast("");
        broadcast(ChatColor.GOLD + "" + ChatColor.BOLD + "=== PARTIE COMMENCÉE ===");
        broadcast("");
    }

    @Override
    public void onExit(GameContext context) {
        gameManager.getTimerManager().stop();
        gameManager.getEffectsManager().stopEffectTask();
    }

    @Override
    public void update(GameContext context, long deltaTime) {
        if (context.isPaused()) return;

        // Check win condition
        if (context.getAlivePlayers().size() <= 1) {
            UUID winner = context.getAlivePlayers().isEmpty() ? null : context.getAlivePlayers().iterator().next();
            gameManager.onGameEnd(winner);
            context.setData("gameEnded", true);
        }
    }

    private void teleportPlayers(GameContext context) {
        World world = Bukkit.getWorld("uhc-world");
        if (world == null) {
            broadcast(ChatColor.RED + "Erreur: Monde UHC introuvable !");
            return;
        }

        List<Player> players = context.getPlayers().stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        Collections.shuffle(players);

        players.forEach(p -> p.addPotionEffect(
                new PotionEffect(PotionEffectType.BLINDNESS, 20 * (players.size() + 2), 1, false, false)
        ));

        final int[] index = {0};
        final double borderRadius = (world.getWorldBorder().getSize() / 2.0) - 20;

        new BukkitRunnable() {
            @Override
            public void run() {
                if (index[0] >= players.size()) {
                    assignChampions(players);
                    GameEventBus.getInstance().publish(new MovementFreezeEvent(false));
                    cancel();
                    return;
                }

                Player player = players.get(index[0]);
                Location loc = randomLocation(world, borderRadius);

                player.teleport(loc);
                setupPlayerForGame(player);

                player.sendMessage(ChatColor.GREEN + "✔ Téléporté !");
                player.playSound(player.getLocation(), Sound.LEVEL_UP, 0.5f, 1.0f);

                index[0]++;
            }
        }.runTaskTimer(gameManager.getPlugin(), 0L, 20L);
    }

    private void assignChampions(List<Player> players) {
        new BukkitRunnable() {
            @Override
            public void run() {
                ChampionAssignment.assignChampionsFromRegistry(players);
                broadcast("");
                broadcast(ChatColor.LIGHT_PURPLE + "✔ Champions assignés !");
                broadcast(ChatColor.GREEN + "PvP activé dans 20s !");
                broadcast("");
            }
        }.runTaskLater(gameManager.getPlugin(), 20L * 10);
    }

    private void setupPlayerForGame(Player player) {
        player.setGameMode(GameMode.SURVIVAL);
        player.setFoodLevel(20);
        player.setHealth(20.0);

        if (InventoryHelper.hasStartInventory()) {
            InventoryHelper inv = InventoryHelper.getStartInventory();
            player.getInventory().setContents(inv.getContents().clone());
            player.getInventory().setArmorContents(inv.getArmor().clone());
        }
    }

    private Location randomLocation(World world, double radius) {
        Random random = new Random();
        double x = (random.nextDouble() * 2 - 1) * radius;
        double z = (random.nextDouble() * 2 - 1) * radius;
        int y = world.getHighestBlockYAt((int) x, (int) z);
        return new Location(world, x + 0.5, y + 1, z + 0.5);
    }

    private void broadcast(String message) {
        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));
    }
}