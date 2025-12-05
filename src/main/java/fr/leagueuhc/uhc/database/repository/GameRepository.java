package fr.leagueuhc.uhc.database.repository;

import fr.leagueuhc.uhc.database.DatabaseManager;
import fr.leagueuhc.uhc.database.model.GameData;

import java.sql.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class GameRepository {

    private final DatabaseManager databaseManager;

    public GameRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public CompletableFuture<Optional<GameData>> findById(int id) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM games WHERE id = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, id);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to find game", e);
            }

            return Optional.empty();
        });
    }

    public CompletableFuture<GameData> create(GameData game) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "INSERT INTO games (start_time, player_count, state, world_seed, border_size, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, game.getStartTime());
                stmt.setInt(2, game.getPlayerCount());
                stmt.setString(3, game.getState());
                stmt.setLong(4, game.getWorldSeed() != null ? game.getWorldSeed() : 0);
                stmt.setInt(5, game.getBorderSize() != null ? game.getBorderSize() : 0);
                stmt.setLong(6, game.getCreatedAt());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        game.setId(rs.getInt(1));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to create game", e);
            }

            return game;
        });
    }

    public CompletableFuture<Void> update(GameData game) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE games SET end_time = ?, duration = ?, winner_uuid = ?, state = ? WHERE id = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                if (game.getEndTime() != null) {
                    stmt.setLong(1, game.getEndTime());
                } else {
                    stmt.setNull(1, Types.BIGINT);
                }

                if (game.getDuration() != null) {
                    stmt.setInt(2, game.getDuration());
                } else {
                    stmt.setNull(2, Types.INTEGER);
                }

                if (game.getWinnerUuid() != null) {
                    stmt.setString(3, game.getWinnerUuid().toString());
                } else {
                    stmt.setNull(3, Types.VARCHAR);
                }

                stmt.setString(4, game.getState());
                stmt.setInt(5, game.getId());

                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update game", e);
            }
        });
    }

    public CompletableFuture<List<GameData>> getRecentGames(int limit) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM games ORDER BY start_time DESC LIMIT ?";
            List<GameData> results = new ArrayList<>();

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, limit);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to get recent games", e);
            }

            return results;
        });
    }

    public CompletableFuture<List<GameData>> getPlayerGames(UUID playerUuid, int limit) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT g.* FROM games g " +
                    "INNER JOIN game_participants gp ON g.id = gp.game_id " +
                    "WHERE gp.player_uuid = ? " +
                    "ORDER BY g.start_time DESC LIMIT ?";
            List<GameData> results = new ArrayList<>();

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, playerUuid.toString());
                stmt.setInt(2, limit);

                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        results.add(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to get player games", e);
            }

            return results;
        });
    }

    public CompletableFuture<Integer> countGames() {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT COUNT(*) FROM games";

            try (Connection conn = databaseManager.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to count games", e);
            }

            return 0;
        });
    }

    private GameData mapResultSet(ResultSet rs) throws SQLException {
        return GameData.builder()
                .id(rs.getInt("id"))
                .startTime(rs.getLong("start_time"))
                .endTime(rs.getLong("end_time") == 0 ? null : rs.getLong("end_time"))
                .duration(rs.getInt("duration") == 0 ? null : rs.getInt("duration"))
                .winnerUuid(rs.getString("winner_uuid") != null ?
                        UUID.fromString(rs.getString("winner_uuid")) : null)
                .playerCount(rs.getInt("player_count"))
                .state(rs.getString("state"))
                .worldSeed(rs.getLong("world_seed"))
                .borderSize(rs.getInt("border_size"))
                .createdAt(rs.getLong("created_at"))
                .build();
    }
}