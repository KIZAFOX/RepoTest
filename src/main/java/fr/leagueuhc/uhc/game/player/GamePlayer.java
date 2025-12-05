package fr.leagueuhc.uhc.game.player;

import fr.leagueuhc.uhc.api.champions.Champion;
import lombok.Data;
import org.bukkit.entity.Player;

import java.util.UUID;

@Data
public class GamePlayer {
    private final UUID uuid;
    private final Player player;

    private Champion champion;

    // Stats
    private int kills;
    private int deaths;
    private double damageDealt;
    private double damageTaken;

    // State
    private boolean alive = true;

    public GamePlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.player = player;
    }

    public void incrementKills() {
        kills++;
    }

    public void incrementDeaths() {
        deaths++;
        alive = false;
    }

    public void addDamageDealt(double damage) {
        damageDealt += damage;
    }

    public void addDamageTaken(double damage) {
        damageTaken += damage;
    }

    public double getKDRatio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }
}