package fr.leagueuhc.uhc.game.player;

import fr.leagueuhc.uhc.api.champions.Champion;
import lombok.Data;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Data
public class GamePlayer {

    private static final Map<UUID, GamePlayer> CACHE = new ConcurrentHashMap<>();

    private final UUID uuid;
    private final Player player;

    private Champion champion;

    private int kills;
    private int deaths;
    private int assists;
    private double damageDealt;
    private double damageTaken;

    private int blocksPlaced;
    private int blocksBroken;
    private double distanceWalked;

    private int diamondsMined;
    private int goldMined;
    private int ironMined;

    private int applesEaten;
    private int goldenApplesEaten;

    private boolean alive = true;
    private long joinTime;
    private long lastActionTime;

    public GamePlayer(Player player) {
        this.uuid = player.getUniqueId();
        this.player = player;
        this.joinTime = System.currentTimeMillis();
        this.lastActionTime = System.currentTimeMillis();

        CACHE.put(uuid, this);
    }

    public void assignChampion(Champion champion) {
        if (this.champion != null) {
            this.champion.onRemove(player);
        }

        this.champion = champion;

        if (champion != null) {
            champion.onAssign(player);
        }
    }

    public boolean hasChampion() {
        return champion != null;
    }

    public void incrementKills() {
        kills++;
        updateLastAction();
    }

    public void incrementDeaths() {
        deaths++;
        alive = false;
        updateLastAction();
    }

    public void incrementAssists() {
        assists++;
        updateLastAction();
    }

    public void addDamageDealt(double damage) {
        damageDealt += damage;
        updateLastAction();
    }

    public void addDamageTaken(double damage) {
        damageTaken += damage;
        updateLastAction();
    }

    public void incrementBlocksPlaced() {
        blocksPlaced++;
        updateLastAction();
    }

    public void incrementBlocksBroken() {
        blocksBroken++;
        updateLastAction();
    }

    public void addDistanceWalked(double distance) {
        distanceWalked += distance;
    }

    public void incrementDiamondsMined() {
        diamondsMined++;
        updateLastAction();
    }

    public void incrementGoldMined() {
        goldMined++;
        updateLastAction();
    }

    public void incrementIronMined() {
        ironMined++;
        updateLastAction();
    }

    public void incrementApplesEaten() {
        applesEaten++;
    }

    public void incrementGoldenApplesEaten() {
        goldenApplesEaten++;
    }

    public double getKDRatio() {
        return deaths == 0 ? kills : (double) kills / deaths;
    }

    public double getKADRatio() {
        return deaths == 0 ? (kills + assists) : (double) (kills + assists) / deaths;
    }

    public int getSurvivalTime() {
        long endTime = alive ? System.currentTimeMillis() : lastActionTime;
        return (int) ((endTime - joinTime) / 1000);
    }

    public int calculateScore() {
        int score = 0;

        score += kills * 100;

        score += assists * 50;

        score += (int) (damageDealt / 10);

        score += diamondsMined * 10;
        score += goldMined * 5;
        score += ironMined * 2;

        // Bonus de survie
        score += getSurvivalTime() / 60;

        return score;
    }

    public static GamePlayer get(Player player) {
        if (player == null) {
            return null;
        }
        return CACHE.get(player.getUniqueId());
    }

    public static GamePlayer get(UUID uuid) {
        return CACHE.get(uuid);
    }

    public static GamePlayer getOrCreate(Player player) {
        return CACHE.computeIfAbsent(player.getUniqueId(), k -> new GamePlayer(player));
    }

    public static void remove(UUID uuid) {
        CACHE.remove(uuid);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static Map<UUID, GamePlayer> getAllPlayers() {
        return new ConcurrentHashMap<>(CACHE);
    }

    private void updateLastAction() {
        this.lastActionTime = System.currentTimeMillis();
    }

    public void resetStats() {
        kills = 0;
        deaths = 0;
        assists = 0;
        damageDealt = 0;
        damageTaken = 0;
        blocksPlaced = 0;
        blocksBroken = 0;
        distanceWalked = 0;
        diamondsMined = 0;
        goldMined = 0;
        ironMined = 0;
        applesEaten = 0;
        goldenApplesEaten = 0;
        alive = true;
    }

    @Override
    public String toString() {
        return "GamePlayer{" +
                "name=" + player.getName() +
                ", kills=" + kills +
                ", deaths=" + deaths +
                ", alive=" + alive +
                ", champion=" + (champion != null ? champion.getName() : "none") +
                '}';
    }
}