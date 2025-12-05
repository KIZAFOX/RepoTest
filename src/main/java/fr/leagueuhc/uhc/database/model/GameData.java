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
public class GameData {

    private int id;
    private long startTime;
    private Long endTime;
    private Integer duration;
    private UUID winnerUuid;
    private int playerCount;
    private String state;
    private Long worldSeed;
    private Integer borderSize;
    private long createdAt;

    public boolean isFinished() {
        return "FINISHED".equals(state) && endTime != null;
    }

    public boolean isInProgress() {
        return "PLAYING".equals(state);
    }

    public int calculateDuration() {
        if (endTime == null) {
            return (int) ((System.currentTimeMillis() - startTime) / 1000);
        }
        return (int) ((endTime - startTime) / 1000);
    }

    public void finish(UUID winner) {
        this.endTime = System.currentTimeMillis();
        this.duration = calculateDuration();
        this.winnerUuid = winner;
        this.state = "FINISHED";
    }
}