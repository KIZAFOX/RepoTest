package fr.leagueuhc.uhc.command.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import org.bukkit.entity.Player;

public class SetupCommand {
    private final LeagueUHC plugin;

    public SetupCommand(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public boolean execute(Player player, String[] args) {
        // TODO: Ouvrir GUI de configuration
        player.sendMessage("");
        player.sendMessage("§6══════════════════════════════");
        player.sendMessage("  §e⚙ Menu Configuration ⚙");
        player.sendMessage("§6══════════════════════════════");
        player.sendMessage("");
        player.sendMessage("§7Fonctionnalité en développement...");
        player.sendMessage("§eUn menu GUI sera bientôt disponible !");
        player.sendMessage("");
        return true;
    }
}