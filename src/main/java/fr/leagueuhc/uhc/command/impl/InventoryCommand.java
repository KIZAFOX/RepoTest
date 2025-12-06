package fr.leagueuhc.uhc.command.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.game.inventory.StartKitManager;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class InventoryCommand {
    private final LeagueUHC plugin;

    public InventoryCommand(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public boolean execute(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage("§c✘ Vous n'avez pas la permission !");
            return true;
        }

        // Si pas d'argument -> Toggle edit mode
        if (args.length == 1) {
            return toggleEditMode(player);
        }

        // Si "check" -> Afficher le kit
        if (args.length == 2 && args[1].equalsIgnoreCase("check")) {
            return showKit(player);
        }

        return true;
    }

    private boolean toggleEditMode(Player player) {
        boolean hasSnapshot = StartKitManager.getSnapshots().containsKey(player.getUniqueId());

        if (!hasSnapshot) {
            // Entrer en mode édition
            StartKitManager.saveSnapshot(player);

            player.setGameMode(GameMode.CREATIVE);
            player.getInventory().clear();
            player.getInventory().setArmorContents(null);

            // Charger le kit actuel s'il existe
            if (StartKitManager.hasStartKit()) {
                StartKitManager.InventorySnapshot kit = StartKitManager.getStartKit();
                player.getInventory().setContents(kit.getContents().clone());
                player.getInventory().setArmorContents(kit.getArmor().clone());
            }

            player.sendMessage("");
            player.sendMessage("§a✔ Mode édition activé !");
            player.sendMessage("§e➜ Configuration du kit universel");
            player.sendMessage("§6⚠ Ce kit sera donné à TOUS les joueurs");
            player.sendMessage("§7Refais §f/uhc inv §7pour sauvegarder");
            player.sendMessage("");
        } else {
            // Sauvegarder et sortir du mode édition
            StartKitManager.saveStartKit(
                    player.getInventory().getContents(),
                    player.getInventory().getArmorContents()
            );

            StartKitManager.restoreSnapshot(player);

            player.sendMessage("");
            player.sendMessage("§a✔ Kit universel sauvegardé !");
            player.sendMessage("§6➜ Tous les joueurs recevront ce kit");
            player.sendMessage("");
        }

        return true;
    }

    private boolean showKit(Player player) {
        if (!StartKitManager.hasStartKit()) {
            player.sendMessage("");
            player.sendMessage("§c✘ Aucun kit universel n'a été créé !");
            player.sendMessage("§7Utilise §f/uhc inv §7pour en créer un");
            player.sendMessage("");
            return true;
        }

        // TODO: Ouvrir GUI de visualisation
        player.sendMessage("§e⚠ GUI de visualisation pas encore implémentée");
        return true;
    }
}