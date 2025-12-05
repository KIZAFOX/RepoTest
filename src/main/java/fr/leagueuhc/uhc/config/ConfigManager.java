package fr.leagueuhc.uhc.config;

import fr.leagueuhc.uhc.LeagueUHC;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.logging.Level;

public class ConfigManager {

    protected final LeagueUHC plugin;

    @Getter
    private FileConfiguration config;
    @Getter
    private FileConfiguration database;
    @Getter
    private FileConfiguration messages;

    public ConfigManager(LeagueUHC plugin) {
        this.plugin = plugin;
    }

    public void loadConfigs() {
        if (!plugin.getDataFolder().exists()) {
            plugin.getDataFolder().mkdirs();
        }

        loadConfig("config.yml");
        this.config = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "config.yml"));
        Settings.load(config);

        loadConfig("database.yml");
        this.database = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "database.yml"));

        loadConfig("messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        Messages.load(messages);

        plugin.getLogger().info("  → Configuration files loaded");
    }

    public void reloadConfigs() {
        loadConfigs();
        plugin.getLogger().info("Configuration reloaded!");
    }

    private void loadConfig(String fileName) {
        File file = new File(plugin.getDataFolder(), fileName);

        if (!file.exists()) {
            try (InputStream in = plugin.getResource(fileName)) {
                if (in != null) {
                    Files.copy(in, file.toPath());
                    plugin.getLogger().info("  → Created default " + fileName);
                } else {
                    plugin.getLogger().warning("  → Could not find default " + fileName + " in resources");
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "  → Could not save " + fileName, e);
            }
        }
    }

    public void saveConfig(String fileName, FileConfiguration config) {
        File file = new File(plugin.getDataFolder(), fileName);
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save " + fileName, e);
        }
    }

}