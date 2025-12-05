package fr.leagueuhc.uhc.game.scenario;

import fr.leagueuhc.uhc.game.GameManager;
import fr.leagueuhc.uhc.game.context.GameContext;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.CraftItemEvent;

import java.util.stream.Collectors;

@Getter
public class ScenarioManager implements Listener {
    private final GameManager gameManager;

    public ScenarioManager(GameManager gameManager) {
        this.gameManager = gameManager;
        Bukkit.getPluginManager().registerEvents(this, gameManager.getPlugin());
    }

    public boolean isActive(Scenario scenario) {
        return gameManager.getGameContext().getActiveScenarios().contains(scenario);
    }

    public void toggle(Scenario scenario) {
        GameContext context = gameManager.getGameContext();
        if (isActive(scenario)) {
            context.getActiveScenarios().remove(scenario);
        } else {
            context.getActiveScenarios().add(scenario);
        }
    }

    public String getActiveScenariosAsString() {
        return gameManager.getGameContext().getActiveScenarios().stream()
                .map(Scenario::getName)
                .collect(Collectors.joining(","));
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        // CutClean logic
        if (isActive(Scenario.CUTCLEAN)) {
            // Auto-smelt ores
        }

        // GrabOre logic
        if (isActive(Scenario.GRAB_ORE)) {
            // Direct to inventory
        }
    }

    @EventHandler
    public void onLavaDamage(EntityDamageEvent event) {
        if (isActive(Scenario.NO_LAVA) && event.getCause() == EntityDamageEvent.DamageCause.LAVA) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onCraft(CraftItemEvent event) {
        if (isActive(Scenario.OUTIL)) {
            // Add enchants to tools
        }
    }
}