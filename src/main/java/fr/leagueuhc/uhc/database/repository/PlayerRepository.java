package fr.leagueuhc.uhc.database.repository;

import fr.leagueuhc.uhc.database.DatabaseManager;
import fr.leagueuhc.uhc.database.model.PlayerData;

import java.sql.*;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class PlayerRepository {

    private final DatabaseManager databaseManager;

    public PlayerRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public CompletableFuture<Optional<PlayerData>> findByUuid(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM players WHERE uuid = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, uuid.toString());

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to find player by UUID", e);
            }

            return Optional.empty();
        });
    }

    public CompletableFuture<Optional<PlayerData>> findByUsername(String username) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "SELECT * FROM players WHERE username = ? COLLATE NOCASE";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, username);

                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(mapResultSet(rs));
                    }
                }
            } catch (SQLException e) {
                throw new RuntimeException("Failed to find player by username", e);
            }

            return Optional.empty();
        });
    }

    public CompletableFuture<Void> save(PlayerData player) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO players (uuid, username, first_join, last_join, total_playtime) " +
                    "VALUES (?, ?, ?, ?, ?) " +
                    "ON CONFLICT(uuid) DO UPDATE SET " +
                    "username = excluded.username, " +
                    "last_join = excluded.last_join, " +
                    "total_playtime = excluded.total_playtime";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, player.getUuid().toString());
                stmt.setString(2, player.getUsername());
                stmt.setLong(3, player.getFirstJoin());
                stmt.setLong(4, player.getLastJoin());
                stmt.setLong(5, player.getTotalPlaytime());

                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to save player", e);
            }
        });
    }

    public CompletableFuture<PlayerData> create(UUID uuid, String username) {
        return CompletableFuture.supplyAsync(() -> {
            long now = System.currentTimeMillis();

            PlayerData player = PlayerData.builder()
                    .uuid(uuid)
                    .username(username)
                    .firstJoin(now)
                    .lastJoin(now)
                    .totalPlaytime(0)
                    .build();

            save(player).join();
            return player;
        });
    }

    public CompletableFuture<Void> updatePlaytime(UUID uuid, long additionalMillis) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE players SET total_playtime = total_playtime + ? WHERE uuid = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setLong(1, additionalMillis);
                stmt.setString(2, uuid.toString());
                stmt.executeUpdate();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to update playtime", e);
            }
        });
    }

    public CompletableFuture<Boolean> delete(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            String sql = "DELETE FROM players WHERE uuid = ?";

            try (Connection conn = databaseManager.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setString(1, uuid.toString());
                return stmt.executeUpdate() > 0;
            } catch (SQLException e) {
                throw new RuntimeException("Failed to delete player", e);
            }
        });
    }

    private PlayerData mapResultSet(ResultSet rs) throws SQLException {
        return PlayerData.builder()
                .uuid(UUID.fromString(rs.getString("uuid")))
                .username(rs.getString("username"))
                .firstJoin(rs.getLong("first_join"))
                .lastJoin(rs.getLong("last_join"))
                .totalPlaytime(rs.getLong("total_playtime"))
                .build();
    }
}