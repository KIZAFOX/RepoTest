package fr.leagueuhc.uhc.config;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

public final class Messages {

    private Messages() {}

    private static final Map<String, String> messages = new HashMap<>();

    public static String PREFIX;

    public static void load(FileConfiguration config) {
        PREFIX = color(config.getString("prefix", "&6[&eLeagueUHC&6]&r"));

        loadSection(config, "");
    }

    private static void loadSection(FileConfiguration config, String path) {
        for (String key : config.getConfigurationSection(path.isEmpty() ? "" : path).getKeys(false)) {
            String fullPath = path.isEmpty() ? key : path + "." + key;

            if (config.isConfigurationSection(fullPath)) {
                loadSection(config, fullPath);
            } else if (config.isString(fullPath)) {
                messages.put(fullPath, color(config.getString(fullPath)));
            }
        }
    }

    public static String get(String key) {
        return messages.getOrDefault(key, "&cMessage not found: " + key);
    }

    public static String get(String key, Object... replacements) {
        String message = get(key);

        if (replacements.length % 2 != 0) {
            throw new IllegalArgumentException("Replacements must be in pairs (placeholder, value)");
        }

        for (int i = 0; i < replacements.length; i += 2) {
            String placeholder = "{" + replacements[i] + "}";
            String value = String.valueOf(replacements[i + 1]);
            message = message.replace(placeholder, value);
        }

        return message;
    }

    public static String getPrefixed(String key) {
        return PREFIX + " " + get(key);
    }

    public static String getPrefixed(String key, Object... replacements) {
        return PREFIX + " " + get(key, replacements);
    }

    public static String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String getGameStarting() {
        return get("game.starting.broadcast");
    }

    public static String getGameStarted() {
        return get("game.started.broadcast");
    }

    public static String getPvpEnabled() {
        return get("game.pvp.enabled");
    }

    public static String getPlayerDeath(String player) {
        return get("game.death.player", "player", player);
    }

    public static String getPlayerKilledBy(String player, String killer) {
        return get("game.death.killed-by", "player", player, "killer", killer);
    }

    public static String getChampionAssigned(String champion) {
        return get("champions.assigned", "champion", champion);
    }

    public static String getAbilityCooldown(String ability, int seconds) {
        return get("champions.ability.cooldown", "ability", ability, "time", seconds);
    }

    public static String getNoPermission() {
        return getPrefixed("errors.no-permission");
    }

    public static String getPlayerOnly() {
        return getPrefixed("errors.player-only");
    }

    public static String getPlayerNotFound() {
        return getPrefixed("errors.player-not-found");
    }

    public static String getGameAlreadyStarted() {
        return getPrefixed("errors.game-already-started");
    }
}