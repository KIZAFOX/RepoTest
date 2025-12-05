package fr.leagueuhc.uhc.api.gui.button;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

@FunctionalInterface
public interface ButtonAction {
    void execute(Player player, Inventory inventory);
}