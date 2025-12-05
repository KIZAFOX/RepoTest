package fr.leagueuhc.uhc.database.repository;

import fr.leagueuhc.uhc.database.DatabaseManager;
import fr.leagueuhc.uhc.database.model.PlayerStats;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class StatsRepository {

    private final DatabaseManager databaseManager;

    public StatsRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public CompletableFuture<Optional<PlayerStats>> findByUuid(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM player_stats WHERE uuid = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, uuid.toString());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to find stats", e);
            }

            return Optional.empty();
        });
    }

    public CompletableFuture<Void> save(PlayerStats stats) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO player_stats " +
                    "(uuid, games_played, wins, kills, deaths, assists, damage_dealt, damage_taken, " +
                    "blocks_broken, blocks_placed, distance_walked, diamonds_mined, gold_mined, " +
                    "iron_mined, apples_eaten, golden_apples_eaten) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON CONFLICT(uuid) DO UPDATE SET " +
                    "games_played = excluded.games_played, wins = excluded.wins, kills = excluded.kills, " +
                    "deaths = excluded.deaths, assists = excluded.assists, damage_dealt = excluded.damage_dealt, " +
                    "damage_taken = excluded.damage_taken, blocks_broken = excluded.blocks_broken, " +
                    "blocks_placed = excluded.blocks_placed, distance_walked = excluded.distance_walked, " +
                    "diamonds_mined = excluded.diamonds_mined, gold_mined = excluded.gold_mined, " +
                    "iron_mined = excluded.iron_mined, apples_eaten = excluded.apples_eaten, " +
                    "golden_apples_eaten = excluded.golden_apples_eaten";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, stats.getUuid().toString());
                stmt.setInt(2, stats.getGamesPlayed());
                stmt.setInt(3, stats.getWins());
                stmt.setInt(4, stats.getKills());
                stmt.setInt(5, stats.getDeaths());
                stmt.setInt(6, stats.getAssists());
                stmt.setDouble(7, stats.getDamageDealt());
                stmt.setDouble(8, stats.getDamageTaken());
                stmt.setInt(9, stats.getBlocksBroken());
                stmt.setInt(10, stats.getBlocksPlaced());
                stmt.setDouble(11, stats.getDistanceWalked());
                stmt.setInt(12, stats.getDiamondsMined());
                stmt.setInt(13, stats.getGoldMined());
                stmt.setInt(14, stats.getIronMined());
                stmt.setInt(15, stats.getApplesEaten());
                stmt.setInt(16, stats.getGoldenApplesEaten());

                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to save stats", e);
            }
        });
    }

    public CompletableFuture<PlayerStats> createDefault(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            PlayerStats stats = PlayerStats.builder()
                    .uuid(uuid)
                    .gamesPlayed(0)
                    .wins(0)
                    .kills(0)
                    .deaths(0)
                    .assists(0)
                    .damageDealt(0.0)
                    .damageTaken(0.0)
                    .blocksBroken(0)
                    .blocksPlaced(0)
                    .distanceWalked(0.0)
                    .diamondsMined(0)
                    .goldMined(0)
                    .ironMined(0)
                    .applesEaten(0)
                    .goldenApplesEaten(0)
                    .build();

            save(stats).join();
            return stats;
        });
    }

    public CompletableFuture<List<PlayerStats>> getTopWins(int limit) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM player_stats ORDER BY wins DESC, games_played ASC LIMIT ?";
            List<PlayerStats> results = new ArrayList<>();

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, limit);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to get top wins", e);
            }

            return results;
        });
    }

    public CompletableFuture<List<PlayerStats>> getTopKills(int limit) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM player_stats ORDER BY kills DESC LIMIT ?";
            List<PlayerStats> results = new ArrayList<>();

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, limit);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to get top kills", e);
            }

            return results;
        });
    }

    public CompletableFuture<Void> incrementStat(UUID uuid, String statName, int amount) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE player_stats SET " + statName + " = " + statName + " + ? WHERE uuid = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, amount);
                stmt.setString(2, uuid.toString());
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to increment stat", e);
            }
        });
    }

    private PlayerStats mapResultSet(ResultSet rs) throws SQLException {
        return PlayerStats.builder()
                .uuid(UUID.fromString(rs.getString("uuid")))
                .gamesPlayed(rs.getInt("games_played"))
                .wins(rs.getInt("wins"))
                .kills(rs.getInt("kills"))
                .deaths(rs.getInt("deaths"))
                .assists(rs.getInt("assists"))
                .damageDealt(rs.getDouble("damage_dealt"))
                .damageTaken(rs.getDouble("damage_taken"))
                .blocksBroken(rs.getInt("blocks_broken"))
                .blocksPlaced(rs.getInt("blocks_placed"))
                .distanceWalked(rs.getDouble("distance_walked"))
                .diamondsMined(rs.getInt("diamonds_mined"))
                .goldMined(rs.getInt("gold_mined"))
                .ironMined(rs.getInt("iron_mined"))
                .applesEaten(rs.getInt("apples_eaten"))
                .goldenApplesEaten(rs.getInt("golden_apples_eaten"))
                .build();
    }
}