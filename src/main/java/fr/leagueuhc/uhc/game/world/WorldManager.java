package fr.leagueuhc.uhc.game.world;

import fr.leagueuhc.uhc.game.GameManager;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.World;

@Getter
public class WorldManager {
    private final GameManager gameManager;
    private World uhcWorld;
    private BorderManager borderManager;

    public WorldManager(GameManager gameManager) {
        this.gameManager = gameManager;
        this.borderManager = new BorderManager(this);
    }

    public void initialize() {
        uhcWorld = Bukkit.getWorld("uhc-world");
        if (uhcWorld != null) {
            setupWorld();
            borderManager.initialize(uhcWorld, 1000);
        }
    }

    private void setupWorld() {
        uhcWorld.setGameRuleValue("doDaylightCycle", "false");
        uhcWorld.setTime(6000);
        uhcWorld.setStorm(false);
        uhcWorld.setThundering(false);
        uhcWorld.setWeatherDuration(Integer.MAX_VALUE);
        uhcWorld.setAutoSave(false);
    }

    public void cleanup() {
        if (uhcWorld != null) {
            borderManager.reset();
        }
    }
}