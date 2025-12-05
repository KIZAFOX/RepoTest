package fr.leagueuhc.uhc.api.gadgets;

import org.bukkit.entity.Player;

public interface Gadget {
    String getName();
    String getDescription();
    void onEnable(Player player);
    void onDisable(Player player);
    void cleanup();
}
