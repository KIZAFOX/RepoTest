package fr.leagueuhc.uhc.api.gui;

import fr.leagueuhc.uhc.api.gui.button.Button;
import fr.leagueuhc.uhc.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public abstract class PaginatedGUI extends GUI {
    protected int page = 0;
    protected int contentStart = 0;
    protected int contentEnd = 44;
    protected List<ItemStack> elements = new ArrayList<>();

    public PaginatedGUI(UUID viewerId, String title, int size) {
        super(viewerId, title, size);
        computeContentRange();
    }

    private void computeContentRange() {
        int rows = this.size / 9;
        if (rows < 2) rows = 2;
        this.contentStart = 0;
        this.contentEnd = (rows - 1) * 9 - 1;
    }

    @Override
    protected void populate() {
        renderPage();
        renderControls();
    }

    protected void renderPage() {
        int slotsPerPage = contentEnd - contentStart + 1;
        int from = page * slotsPerPage;
        int to = Math.min(from + slotsPerPage, elements.size());

        for (int i = contentStart; i <= contentEnd; i++) {
            inventory.setItem(i, null);
        }

        int idx = contentStart;
        for (int i = from; i < to; i++) {
            inventory.setItem(idx++, elements.get(i));
        }
    }

    protected void renderControls() {
        int rows = size / 9;
        int base = (rows - 1) * 9;

        Button previous = new Button(
                createControlItem("§aPrécédent"),
                (p, inv) -> {
                    if (page > 0) {
                        page--;
                        refresh();
                    }
                },
                true
        );

        Button next = new Button(
                createControlItem("§aSuivant"),
                (p, inv) -> {
                    int maxPages = (int) Math.ceil((double) elements.size() / (contentEnd - contentStart + 1));
                    if (page < maxPages - 1) {
                        page++;
                        refresh();
                    }
                },
                true
        );

        int maxPages = Math.max(1, (int) Math.ceil((double) elements.size() / (contentEnd - contentStart + 1)));
        Button indicator = new Button(
                createControlItem("§ePage " + (page + 1) + "/" + maxPages),
                (p, inv) -> {},
                true
        );

        setButton(base + 3, previous);
        setButton(base + 4, indicator);
        setButton(base + 5, next);
    }

    protected ItemStack createControlItem(String name) {
        return new ItemBuilder(Material.PAPER)
                .setName(name)
                .toItemStack();
    }

    public void addElement(ItemStack item) {
        elements.add(item);
    }

    public void addElements(Collection<ItemStack> items) {
        elements.addAll(items);
    }

    public void clearElements() {
        elements.clear();
        page = 0;
    }

    @Override
    public void open(Player player) {
        if (inventory == null) {
            createInventory();
        }
        renderPage();
        super.open(player);
    }
}