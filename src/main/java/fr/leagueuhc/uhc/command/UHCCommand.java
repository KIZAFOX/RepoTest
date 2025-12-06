package fr.leagueuhc.uhc.command.impl;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.api.champions.ChampionRegistry;
import fr.leagueuhc.uhc.config.Messages;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class UHCCommand implements CommandExecutor, TabCompleter {

    private final LeagueUHC plugin;
    private final SetupCommand setupCommand;
    private final PregenCommand pregenCommand;
    private final InventoryCommand inventoryCommand;
    private final StatsCommand statsCommand;

    public UHCCommand(LeagueUHC plugin) {
        this.plugin = plugin;
        this.setupCommand = new SetupCommand(plugin);
        this.pregenCommand = new PregenCommand(plugin);
        this.inventoryCommand = new InventoryCommand(plugin);
        this.statsCommand = new StatsCommand(plugin);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Messages.getPlayerOnly());
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            sendHelp(player);
            return true;
        }

        String subCommand = args[0].toLowerCase();

        switch (subCommand) {
            case "setup":
                return setupCommand.execute(player, args);

            case "pregen":
                return pregenCommand.execute(player, args);

            case "inv":
            case "inventory":
                return inventoryCommand.execute(player, args);

            case "scenarios":
                return handleScenariosCommand(player);

            case "rules":
                return handleRulesCommand(player);

            case "stats":
                return statsCommand.execute(player, args);

            case "start":
                return handleStartCommand(player);

            case "stop":
                return handleStopCommand(player);

            case "op":
                return handleOpCommand(player, args);

            case "host":
                return handleHostCommand(player, args);

            case "help":
            case "?":
            default:
                sendHelp(player);
                return true;
        }
    }

    private void sendHelp(Player player) {
        player.sendMessage("");
        player.sendMessage("§6══════════════════════════════");
        player.sendMessage("  §e⚔ §lLeagueUHC §e⚔");
        player.sendMessage("§6══════════════════════════════");
        player.sendMessage("");
        player.sendMessage("§6┃ §eConfiguration:");
        player.sendMessage("§6┣ §f/uhc setup §7- Menu de configuration");
        player.sendMessage("§6┣ §f/uhc pregen [action] §7- Gérer la pregen");
        player.sendMessage("§6┣ §f/uhc inv §7- Config inventaire départ");
        player.sendMessage("§6┣ §f/uhc scenarios §7- Gérer les scénarios");
        player.sendMessage("§6┣ §f/uhc rules §7- Afficher les règles");
        player.sendMessage("");
        player.sendMessage("§6┃ §eGestion:");
        player.sendMessage("§6┣ §f/uhc start §7- Lancer la partie");
        player.sendMessage("§6┣ §f/uhc stop §7- Arrêter la partie");
        player.sendMessage("§6┣ §f/uhc stats [joueur] §7- Voir les stats");
        player.sendMessage("");
        player.sendMessage("§6┃ §eAdmin:");
        player.sendMessage("§6┣ §f/uhc op [joueur] §7- Toggle opérateur");
        player.sendMessage("§6┗ §f/uhc host [joueur] §7- Toggle host");
        player.sendMessage("");
    }

    private boolean handleScenariosCommand(Player player) {
        if (!hasPermission(player)) {
            player.sendMessage(Messages.getNoPermission());
            return true;
        }

        // TODO: Ouvrir GUI des scénarios
        player.sendMessage("§e⚠ Fonctionnalité en développement");
        return true;
    }

    private boolean handleRulesCommand(Player player) {
        player.sendMessage("");
        player.sendMessage("§6═══════════════════════════════");
        player.sendMessage("     §e§l⚔ RÈGLES DE LA PARTIE ⚔");
        player.sendMessage("§6═══════════════════════════════");
        player.sendMessage("");
        player.sendMessage("§aEffets actifs:");
        // TODO: Afficher les effets du contexte
        player.sendMessage("");
        player.sendMessage("§dScénarios activés:");
        // TODO: Afficher les scénarios du contexte
        player.sendMessage("");
        player.sendMessage("§6═══════════════════════════════");
        return true;
    }

    private boolean handleStartCommand(Player player) {
        if (!hasPermission(player)) {
            player.sendMessage(Messages.getNoPermission());
            return true;
        }

        String currentState = plugin.getGameManager().getCurrentState();

        if (!"IDLE".equals(currentState)) {
            player.sendMessage(Messages.getGameAlreadyStarted());
            return true;
        }

        plugin.getGameManager().getGameContext().setData("hostStarted", true);
        player.sendMessage("§a✔ Lancement de la partie...");
        return true;
    }

    private boolean handleStopCommand(Player player) {
        if (!hasPermission(player)) {
            player.sendMessage(Messages.getNoPermission());
            return true;
        }

        String currentState = plugin.getGameManager().getCurrentState();

        if ("IDLE".equals(currentState) || "FINISHED".equals(currentState)) {
            player.sendMessage("§c✘ Aucune partie en cours !");
            return true;
        }

        plugin.getGameManager().getGameContext().setData("gameEnded", true);
        player.sendMessage("§a✔ Arrêt de la partie...");
        return true;
    }

    private boolean handleOpCommand(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage(Messages.getNoPermission());
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("§cUsage: /uhc op <joueur>");
            return true;
        }

        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(Messages.getPlayerNotFound());
            return true;
        }

        target.setOp(!target.isOp());

        if (target.isOp()) {
            player.sendMessage("§a✔ Droits opérateur donnés à §e" + target.getName());
            target.sendMessage("§a✔ Vous avez reçu les droits opérateur");
        } else {
            player.sendMessage("§c✘ Droits opérateur retirés à §e" + target.getName());
            target.sendMessage("§c✘ Vous avez perdu les droits opérateur");
        }

        return true;
    }

    private boolean handleHostCommand(Player player, String[] args) {
        if (!player.isOp()) {
            player.sendMessage(Messages.getNoPermission());
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("§cUsage: /uhc host <joueur>");
            return true;
        }

        Player target = plugin.getServer().getPlayer(args[1]);
        if (target == null) {
            player.sendMessage(Messages.getPlayerNotFound());
            return true;
        }

        boolean hasHost = target.hasPermission("host.admin");

        if (hasHost) {
            // TODO: Retirer la permission (nécessite un plugin de permissions)
            player.sendMessage("§c⚠ Système de permissions requis pour gérer les hosts");
        } else {
            target.addAttachment(plugin, "host.admin", true);
            player.sendMessage("§a✔ Droits de host donnés à §e" + target.getName());
            target.sendMessage("§a✔ Vous avez reçu les droits de host");
        }

        return true;
    }

    private boolean hasPermission(Player player) {
        return player.isOp() || player.hasPermission("host.admin");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            List<String> subCommands = Arrays.asList(
                    "setup", "pregen", "inv", "inventory", "scenarios",
                    "rules", "stats", "start", "stop", "op", "host", "help"
            );

            String input = args[0].toLowerCase();
            completions.addAll(subCommands.stream()
                    .filter(cmd1 -> cmd1.startsWith(input))
                    .collect(Collectors.toList()));
        }

        else if (args.length == 2) {
            String subCommand = args[0].toLowerCase();

            switch (subCommand) {
                case "pregen":
                    completions.addAll(Arrays.asList("start", "stop", "pause", "resume", "check", "spawn"));
                    break;
                case "inv":
                case "inventory":
                    completions.add("check");
                    break;
                case "op":
                case "host":
                case "stats":
                    completions.addAll(plugin.getServer().getOnlinePlayers().stream()
                            .map(Player::getName)
                            .collect(Collectors.toList()));
                    break;
            }
        }

        return completions;
    }
}