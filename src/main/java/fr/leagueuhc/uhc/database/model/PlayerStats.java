package fr.leagueuhc.uhc.database.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlayerStats {
    // Player info
    private UUID playerUuid;
    private String username;

    // Overall stats
    private int gamesPlayed;
    private int wins;
    private int kills;
    private int deaths;
    private double winRate;

    // Per-game stats
    private double damageDealt;
    private double damageTaken;
    private String champion;

    public double getKDRatio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }

    public double getAverageDamage() {
        return gamesPlayed == 0 ? 0.0 : damageDealt / gamesPlayed;
    }
}