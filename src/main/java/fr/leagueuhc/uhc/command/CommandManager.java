package fr.leagueuhc.uhc.command;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.command.impl.*;
import fr.leagueuhc.uhc.command.impl.UHCCommand;

public class CommandManager {
    private final LeagueUHC plugin;

    public CommandManager(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public void registerCommands() {
        UHCCommand uhcCommand = new UHCCommand(plugin);
        plugin.getCommand("uhc").setExecutor(uhcCommand);
        plugin.getCommand("uhc").setTabCompleter(uhcCommand);
    }
}