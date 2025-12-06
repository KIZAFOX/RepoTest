package fr.leagueuhc.uhc.command.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.database.model.PlayerStats;
import org.bukkit.entity.Player;

import java.util.UUID;

public class StatsCommand {
    private final LeagueUHC plugin;

    public StatsCommand(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public boolean execute(Player player, String[] args) {
        Player target = player;

        if (args.length >= 2) {
            target = plugin.getServer().getPlayer(args[1]);
            if (target == null) {
                player.sendMessage("§c✘ Joueur introuvable !");
                return true;
            }
        }

        UUID targetUuid = target.getUniqueId();
        String targetName = target.getName();

        player.sendMessage("§e⏳ Chargement des statistiques...");

        plugin.getDatabaseManager().getStatsRepository()
                .findByUuid(targetUuid)
                .thenAccept(optStats -> {
                    if (!optStats.isPresent()) {
                        player.sendMessage("§7Aucune statistique trouvée pour " + targetName);
                        return;
                    }

                    PlayerStats stats = optStats.get();
                    displayStats(player, targetName, stats);
                })
                .exceptionally(ex -> {
                    player.sendMessage("§c✘ Erreur lors du chargement des stats");
                    plugin.getLogger().severe("Error loading stats: " + ex.getMessage());
                    return null;
                });

        return true;
    }

    private void displayStats(Player player, String targetName, PlayerStats stats) {
        player.sendMessage("");
        player.sendMessage("§6═══ §eStatistiques de " + targetName + " §6═══");
        player.sendMessage("");
        player.sendMessage("§eParties jouées: §f" + stats.getGamesPlayed());
        player.sendMessage("§eVictoires: §f" + stats.getWins());
        player.sendMessage("§eÉliminations: §f" + stats.getKills());
        player.sendMessage("§eMorts: §f" + stats.getDeaths());
        player.sendMessage("§eK/D Ratio: §f" + String.format("%.2f", stats.getKDRatio()));
        player.sendMessage("");
    }
}