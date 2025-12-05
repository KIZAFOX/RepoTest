package fr.leagueuhc.uhc.game.inventory;

import lombok.Getter;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class StartKitManager {
    private static final UUID START_KIT_KEY = UUID.fromString("00000000-0000-0000-0000-000000000000");

    @Getter
    private static final Map<UUID, InventorySnapshot> snapshots = new HashMap<>();

    public static void saveStartKit(ItemStack[] contents, ItemStack[] armor) {
        snapshots.put(START_KIT_KEY, new InventorySnapshot(contents, armor, GameMode.SURVIVAL));
    }

    public static InventorySnapshot getStartKit() {
        return snapshots.get(START_KIT_KEY);
    }

    public static boolean hasStartKit() {
        return snapshots.containsKey(START_KIT_KEY);
    }

    public static void saveSnapshot(Player player) {
        snapshots.put(player.getUniqueId(), new InventorySnapshot(
                player.getInventory().getContents(),
                player.getInventory().getArmorContents(),
                player.getGameMode()
        ));
    }

    public static void restoreSnapshot(Player player) {
        InventorySnapshot snapshot = snapshots.remove(player.getUniqueId());
        if (snapshot != null) {
            player.getInventory().setContents(snapshot.getContents());
            player.getInventory().setArmorContents(snapshot.getArmor());
            player.setGameMode(snapshot.getGameMode());
        }
    }

    @Getter
    public static class InventorySnapshot {
        private final ItemStack[] contents;
        private final ItemStack[] armor;
        private final GameMode gameMode;

        public InventorySnapshot(ItemStack[] contents, ItemStack[] armor, GameMode gameMode) {
            this.contents = contents.clone();
            this.armor = armor.clone();
            this.gameMode = gameMode;
        }
    }
}