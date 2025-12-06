package fr.leagueuhc.uhc.api.champions.abilities;

import fr.leagueuhc.uhc.game.player.GamePlayer;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;

/**
 * Classe de base pour toutes les capacités de champions
 */
@Getter
public abstract class Ability {

    private final String name;
    private final String description;
    private final ItemStack triggerItem;
    private final int cooldownTicks;
    private final TriggerType triggerType;

    public enum TriggerType {
        RIGHT_CLICK_ITEM,
        LEFT_CLICK_ITEM,
        BLOCK_PLACE,
        PROJECTILE_LAUNCH,
        PASSIVE_TICK,
        ON_HIT,
        ON_DAMAGE_TAKEN
    }

    protected Ability(String name, String description, ItemStack triggerItem,
                      int cooldownTicks, TriggerType triggerType) {
        this.name = name;
        this.description = description;
        this.triggerItem = triggerItem;
        this.cooldownTicks = cooldownTicks;
        this.triggerType = triggerType;
    }

    /**
     * Exécute la capacité
     */
    public abstract void execute(GamePlayer caster, AbilityContext context);

    /**
     * Vérifie si la capacité peut être utilisée
     */
    public boolean canUse(GamePlayer player) {
        return !AbilityCooldown.isOnCooldown(player.getPlayer().getUniqueId(), this.name);
    }

    /**
     * Applique le cooldown après utilisation
     */
    public void applyCooldown(GamePlayer player) {
        AbilityCooldown.setCooldown(player.getPlayer().getUniqueId(), this.name, this.cooldownTicks);
    }
}