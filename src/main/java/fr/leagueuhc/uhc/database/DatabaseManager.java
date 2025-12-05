package fr.leagueuhc.uhc.database;

import fr.leagueuhc.uhc.LeagueUHC;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import fr.leagueuhc.uhc.database.migration.DatabaseMigration;
import fr.leagueuhc.uhc.database.repository.GameRepository;
import fr.leagueuhc.uhc.database.repository.PlayerRepository;
import fr.leagueuhc.uhc.database.repository.StatsRepository;
import lombok.Getter;

import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;

@Getter
public class DatabaseManager {

    private final LeagueUHC plugin;
    private HikariDataSource dataSource;
    private String databaseType;

    private PlayerRepository playerRepository;
    private StatsRepository statsRepository;
    private GameRepository gameRepository;

    public DatabaseManager(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public void initialize() {
        FileConfiguration dbConfig = plugin.getConfigManager().getDatabase();
        this.databaseType = dbConfig.getString("type", "sqlite").toLowerCase();

        try {
            HikariConfig config = createHikariConfig(dbConfig);
            this.dataSource = new HikariDataSource(config);

            plugin.getLogger().info("  → Database connected (" + databaseType + ")");

            initializeRepositories();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to initialize database!", e);
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    private HikariConfig createHikariConfig(FileConfiguration dbConfig) {
        HikariConfig config = new HikariConfig();

        switch (databaseType) {
            case "sqlite":
                configureSQLite(config, dbConfig);
                break;
            case "mysql":
            case "mariadb":
                configureMySQL(config, dbConfig);
                break;
            case "postgresql":
                configurePostgreSQL(config, dbConfig);
                break;
            default:
                throw new IllegalArgumentException("Unsupported database type: " + databaseType);
        }

        config.setMinimumIdle(dbConfig.getInt("hikari.pool-size.minimum", 2));
        config.setMaximumPoolSize(dbConfig.getInt("hikari.pool-size.maximum", 10));
        config.setConnectionTimeout(dbConfig.getLong("hikari.connection-timeout", 30000));
        config.setIdleTimeout(dbConfig.getLong("hikari.idle-timeout", 600000));
        config.setMaxLifetime(dbConfig.getLong("hikari.max-lifetime", 1800000));
        config.setLeakDetectionThreshold(dbConfig.getLong("hikari.leak-detection-threshold", 60000));

        config.setPoolName("LeagueUHC-Pool");

        return config;
    }

    private void configureSQLite(HikariConfig config, FileConfiguration dbConfig) {
        String fileName = dbConfig.getString("sqlite.file", "leagueuhc.db");
        File dbFile = new File(plugin.getDataFolder(), fileName);

        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setDriverClassName("org.sqlite.JDBC");
        config.setConnectionTestQuery("SELECT 1");

        config.addDataSourceProperty("journal_mode", "WAL");
        config.addDataSourceProperty("synchronous", "NORMAL");
        config.addDataSourceProperty("cache_size", "10000");
        config.addDataSourceProperty("temp_store", "MEMORY");
    }

    private void configureMySQL(HikariConfig config, FileConfiguration dbConfig) {
        String host = dbConfig.getString("mysql.host", "localhost");
        int port = dbConfig.getInt("mysql.port", 3306);
        String database = dbConfig.getString("mysql.database", "leagueuhc");
        String username = dbConfig.getString("mysql.username", "root");
        String password = dbConfig.getString("mysql.password", "");

        config.setJdbcUrl("jdbc:mysql://" + host + ":" + port + "/" + database);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");

        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.addDataSourceProperty("useServerPrepStmts", "true");
        config.addDataSourceProperty("useLocalSessionState", "true");
        config.addDataSourceProperty("rewriteBatchedStatements", "true");
        config.addDataSourceProperty("cacheResultSetMetadata", "true");
        config.addDataSourceProperty("cacheServerConfiguration", "true");
        config.addDataSourceProperty("elideSetAutoCommits", "true");
        config.addDataSourceProperty("maintainTimeStats", "false");

        if (dbConfig.contains("mysql.options")) {
            dbConfig.getConfigurationSection("mysql.options").getKeys(false).forEach(key -> {
                config.addDataSourceProperty(key, dbConfig.getString("mysql.options." + key));
            });
        }
    }

    private void configurePostgreSQL(HikariConfig config, FileConfiguration dbConfig) {
        String host = dbConfig.getString("postgresql.host", "localhost");
        int port = dbConfig.getInt("postgresql.port", 5432);
        String database = dbConfig.getString("postgresql.database", "leagueuhc");
        String username = dbConfig.getString("postgresql.username", "postgres");
        String password = dbConfig.getString("postgresql.password", "");
        String schema = dbConfig.getString("postgresql.schema", "public");

        config.setJdbcUrl("jdbc:postgresql://" + host + ":" + port + "/" + database);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName("org.postgresql.Driver");
        config.setSchema(schema);

        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
    }

    private void initializeRepositories() {
        this.playerRepository = new PlayerRepository(this);
        this.statsRepository = new StatsRepository(this);
        this.gameRepository = new GameRepository(this);

        plugin.getLogger().info("  → Repositories initialized");
    }

    public void runMigrations() {
        try {
            DatabaseMigration migration = new DatabaseMigration(this);
            migration.runMigrations();
            plugin.getLogger().info("  → Database migrations completed");
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to run migrations!", e);
        }
    }

    public Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("DataSource is not available");
        }
        return dataSource.getConnection();
    }

    public void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            plugin.getLogger().info("  → Database connection closed");
        }
    }

    public boolean isConnected() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}