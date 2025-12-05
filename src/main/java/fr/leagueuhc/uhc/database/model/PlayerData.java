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
public class PlayerData {

    private UUID uuid;
    private String username;
    private long firstJoin;
    private long lastJoin;
    private long totalPlaytime;

    public boolean isNew() {
        return firstJoin == lastJoin;
    }

    public void updateLastJoin() {
        this.lastJoin = System.currentTimeMillis();
    }

    public void addPlaytime(long milliseconds) {
        this.totalPlaytime += milliseconds;
    }
}