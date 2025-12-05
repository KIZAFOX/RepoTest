package fr.leagueuhc.uhc.api.gadgets;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.api.gadgets.impl.CrownGadget;
import fr.leagueuhc.uhc.api.gadgets.impl.RainbowWalkGadget;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class GadgetManager {
    private final LeagueUHC plugin;
    private final Map<UUID, Gadget> activeGadgets = new HashMap<>();
    private final Map<String, Gadget> availableGadgets = new HashMap<>();

    public GadgetManager(LeagueUHC plugin) {
        this.plugin = plugin;
        registerGadgets();
    }

    private void registerGadgets() {
        registerGadget(new CrownGadget(plugin));
        registerGadget(new RainbowWalkGadget(plugin));
    }

    public void registerGadget(Gadget gadget) {
        availableGadgets.put(gadget.getName().toLowerCase(), gadget);
    }

    public void activateGadget(Player player, String gadgetName) {
        Gadget gadget = availableGadgets.get(gadgetName.toLowerCase());
        if (gadget == null) {
            player.sendMessage("§cGadget introuvable !");
            return;
        }

        // Disable current gadget if any
        disableGadget(player);

        // Activate new gadget
        gadget.onEnable(player);
        activeGadgets.put(player.getUniqueId(), gadget);
        player.sendMessage("§aGadget activé : §e" + gadget.getName());
    }

    public void disableGadget(Player player) {
        Gadget gadget = activeGadgets.remove(player.getUniqueId());
        if (gadget != null) {
            gadget.onDisable(player);
        }
    }

    public Gadget getActiveGadget(Player player) {
        return activeGadgets.get(player.getUniqueId());
    }

    public void cleanup() {
        activeGadgets.values().forEach(gadget -> gadget.cleanup());
        activeGadgets.clear();
    }
}