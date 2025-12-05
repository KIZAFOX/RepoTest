package fr.leagueuhc.uhc.api.gui;

import fr.leagueuhc.uhc.api.gui.button.Button;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public abstract class GUI {
    protected final UUID viewerId;
    protected String title;
    protected int size;
    protected Inventory inventory;
    protected Map<Integer, Button> buttons = new HashMap<>();

    public GUI(UUID viewerId, String title, int size) {
        this.viewerId = viewerId;
        this.title = title;
        this.size = normalizeSize(size);
    }

    protected abstract void populate();

    public void open(Player player) {
        if (inventory == null) {
            createInventory();
        }
        player.openInventory(inventory);
        GUIManager.trackGUI(player, this);
    }

    public void close(Player player) {
        player.closeInventory();
    }

    protected void createInventory() {
        inventory = Bukkit.createInventory(null, size, title);
        populate();
        refresh();
    }

    protected void refresh() {
        if (inventory == null) return;
        inventory.clear();
        buttons.forEach((slot, button) -> inventory.setItem(slot, button.getItem()));
    }

    public void setButton(int slot, Button button) {
        buttons.put(slot, button);
        if (inventory != null) {
            inventory.setItem(slot, button.getItem());
        }
    }

    public void handleClick(InventoryClickEvent event) {
        int slot = event.getRawSlot();
        Button button = buttons.get(slot);

        if (button != null) {
            if (button.isCancelClick()) {
                event.setCancelled(true);
            }

            if (event.getWhoClicked() instanceof Player) {
                button.getAction().execute((Player) event.getWhoClicked(), inventory);
            }
        }
    }

    public void handleClose(InventoryCloseEvent event) {
        GUIManager.untrackGUI((Player) event.getPlayer());
    }

    private int normalizeSize(int size) {
        if (size < 9) size = 9;
        if (size > 54) size = 54;
        if (size % 9 != 0) size = ((size / 9) + 1) * 9;
        return size;
    }
}