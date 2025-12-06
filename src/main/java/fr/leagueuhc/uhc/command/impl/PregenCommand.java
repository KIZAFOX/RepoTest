package fr.leagueuhc.uhc.command.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.game.world.pregen.PregenManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class PregenCommand {
    private final LeagueUHC plugin;
    private PregenManager pregenManager;

    public PregenCommand(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public boolean execute(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage("§c✘ Vous n'avez pas la permission !");
            return true;
        }

        if (args.length < 2) {
            sendUsage(player);
            return true;
        }

        String action = args[1].toLowerCase();

        switch (action) {
            case "start":
                return handleStart(player);
            case "stop":
                return handleStop(player);
            case "pause":
                return handlePause(player);
            case "resume":
                return handleResume(player);
            case "check":
                return handleCheck(player);
            case "spawn":
                return handleSpawn(player);
            default:
                sendUsage(player);
                return true;
        }
    }

    private boolean handleStart(Player player) {
        World world = Bukkit.getWorld("uhc-world");

        if (world == null) {
            player.sendMessage("§c✘ Le monde UHC n'existe pas encore !");
            player.sendMessage("§eIl sera créé automatiquement lors du lancement de la partie.");
            return true;
        }

        if (pregenManager != null && pregenManager.isRunning()) {
            player.sendMessage("§c✘ Une prégen est déjà en cours !");
            return true;
        }

        player.sendMessage("§a✔ Lancement de la pré-génération...");

        pregenManager = new PregenManager(plugin, world, 500); // 500 blocs de rayon
        pregenManager.start();

        return true;
    }

    private boolean handleStop(Player player) {
        if (pregenManager == null || !pregenManager.isRunning()) {
            player.sendMessage("§c✘ Aucune prégen en cours !");
            return true;
        }

        pregenManager.stop();
        player.sendMessage("§c✘ Pré-génération annulée !");
        return true;
    }

    private boolean handlePause(Player player) {
        player.sendMessage("§e⚠ Fonctionnalité pas encore implémentée");
        return true;
    }

    private boolean handleResume(Player player) {
        player.sendMessage("§e⚠ Fonctionnalité pas encore implémentée");
        return true;
    }

    private boolean handleCheck(Player player) {
        World world = Bukkit.getWorld("uhc-world");

        if (world == null) {
            player.sendMessage("§c✘ Le monde UHC n'existe pas !");
            return true;
        }

        player.teleport(new Location(world, 0, 150, 0));
        player.sendMessage("§a✔ Téléporté dans uhc-world");
        return true;
    }

    private boolean handleSpawn(Player player) {
        World world = Bukkit.getWorlds().get(0);
        player.teleport(world.getSpawnLocation());
        player.sendMessage("§a✔ Retour au lobby");
        return true;
    }

    private void sendUsage(Player player) {
        player.sendMessage("§cUsage: /uhc pregen <action>");
        player.sendMessage("§7• §fstart §7- Lance la pregen");
        player.sendMessage("§7• §fstop §7- Annule la pregen");
        player.sendMessage("§7• §fcheck §7- Téléporte sur la map UHC");
        player.sendMessage("§7• §fspawn §7- Retour au lobby");
    }
}