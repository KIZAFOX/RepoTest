package fr.leagueuhc.uhc.database.migration;

import fr.leagueuhc.uhc.database.DatabaseManager;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.logging.Level;

public class DatabaseMigration {

    private final DatabaseManager databaseManager;

    public DatabaseMigration(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    public void runMigrations() {
        try (Connection conn = databaseManager.getConnection()) {
            executeSchemaFile(conn);
        } catch (Exception e) {
            databaseManager.getPlugin().getLogger().log(Level.SEVERE, "Migration failed!", e);
            throw new RuntimeException("Failed to run migrations", e);
        }
    }

    private void executeSchemaFile(Connection conn) throws Exception {
        InputStream in = getClass().getClassLoader().getResourceAsStream("sql/schema.sql");

        if (in == null) {
            throw new RuntimeException("schema.sql not found in resources!");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {
            StringBuilder sql = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }

                sql.append(line).append(" ");

                if (line.endsWith(";")) {
                    executeStatement(conn, sql.toString());
                    sql.setLength(0);
                }
            }

            if (sql.length() > 0) {
                executeStatement(conn, sql.toString());
            }
        }
    }

    private void executeStatement(Connection conn, String sql) throws Exception {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}