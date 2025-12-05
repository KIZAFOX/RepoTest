package fr.leagueuhc.uhc.api.champions;

import fr.leagueuhc.uhc.api.champions.abilities.Ability;
import lombok.Getter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a champion that players can select
 * Each champion has unique abilities and characteristics
 */
@Getter
public abstract class Champion {

    private final String name;
    private final String description;
    private final Material iconMaterial;
    private final List<Ability> abilities;
    private final ChampionRole role;
    private final ChampionDifficulty difficulty;

    public Champion(String name, String description, Material iconMaterial, ChampionRole role, ChampionDifficulty difficulty) {
        this.name = name;
        this.description = description;
        this.iconMaterial = iconMaterial;
        this.abilities = new ArrayList<>();
        this.role = role;
        this.difficulty = difficulty;
    }

    /**
     * Called when a player is assigned this champion
     */
    public abstract void onAssign(final Player player);

    /**
     * Called when a player loses this champion
     */
    public abstract void onRemove(final Player player);

    /**
     * Called every second while the champion is active
     */
    public void onTick(final Player player) { }

    /**
     * Get the icon item for GUI display
     */
    public ItemStack getIcon() {
        return new ItemStack(iconMaterial);
    }

    /**
     * Register an ability for this champion
     */
    protected void registerAbility(Ability ability) {
        this.abilities.add(ability);
    }

    public Ability getAbility(final int index) {
        if (index >= 0 && index < abilities.size()) return abilities.get(index);
        return null;
    }

    @Getter
    public enum ChampionRole {
        ASSASSIN("Assassin"),
        MAGE("Mage"),
        FIGHTER("Fighter"),
        TANK("Tank"),
        MARKSMAN("Marksman"),
        SUPPORT("Support");

        private final String displayName;

        ChampionRole(String displayName) {
            this.displayName = displayName;
        }

    }

    @Getter
    public enum ChampionDifficulty {
        EASY("Facile"),
        MEDIUM("Moyen"),
        HARD("Difficile");

        private final String displayName;

        ChampionDifficulty(String displayName) {
            this.displayName = displayName;
        }

    }
}