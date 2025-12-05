package fr.leagueuhc.uhc.api.gui.button;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;

@Getter
@AllArgsConstructor
public class Button {
    private final ItemStack item;
    private final ButtonAction action;
    private final boolean cancelClick;

    public Button(ItemStack item, ButtonAction action) {
        this(item, action, true);
    }
}