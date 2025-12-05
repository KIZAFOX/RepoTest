package fr.leagueuhc.uhc.api.gui;

import fr.leagueuhc.uhc.LeagueUHC;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GUIManager implements Listener {
    @Getter
    private static final Map<UUID, GUI> activeGUIs = new ConcurrentHashMap<>();
    private final LeagueUHC plugin;

    public GUIManager(LeagueUHC plugin) {
        this.plugin = plugin;
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    public static void trackGUI(Player player, GUI gui) {
        activeGUIs.put(player.getUniqueId(), gui);
    }

    public static void untrackGUI(Player player) {
        activeGUIs.remove(player.getUniqueId());
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        GUI gui = activeGUIs.get(player.getUniqueId());

        if (gui != null && event.getInventory().equals(gui.getInventory())) {
            gui.handleClick(event);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;

        Player player = (Player) event.getPlayer();
        GUI gui = activeGUIs.remove(player.getUniqueId());

        if (gui != null) {
            gui.handleClose(event);
        }
    }
}