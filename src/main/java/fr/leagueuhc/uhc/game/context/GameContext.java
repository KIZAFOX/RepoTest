package fr.leagueuhc.uhc.game.context;

import fr.leagueuhc.uhc.config.Settings;
import fr.leagueuhc.uhc.game.scenario.Scenario;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class GameContext {

    // ═══════════════════════════════════════════════════════════
    //                    PARAMÈTRES DE JEU
    // ═══════════════════════════════════════════════════════════

    private int maxPlayers;
    private int countdown;
    private boolean isPaused;

    // ═══════════════════════════════════════════════════════════
    //                    DONNÉES JOUEURS
    // ═══════════════════════════════════════════════════════════

    private final Map<UUID, Integer> playerScores;
    private final Set<UUID> alivePlayers;
    private final Set<UUID> allPlayers;

    // ═══════════════════════════════════════════════════════════
    //                    DONNÉES GÉNÉRIQUES
    // ═══════════════════════════════════════════════════════════

    private final Map<String, Object> gameData;

    // ═══════════════════════════════════════════════════════════
    //                    SCÉNARIOS & EFFETS
    // ═══════════════════════════════════════════════════════════

    private final Set<Scenario> activeScenarios;
    private final Map<Scenario, Integer> scenarioPercentages;
    private final Map<PotionEffectType, Integer> effectPercentages;

    public GameContext() {
        this.maxPlayers = Settings.GAME_MAX_PLAYERS;
        this.countdown = Settings.GAME_COUNTDOWN;
        this.isPaused = false;

        this.playerScores = new ConcurrentHashMap<>();
        this.alivePlayers = ConcurrentHashMap.newKeySet();
        this.allPlayers = ConcurrentHashMap.newKeySet();
        this.gameData = new ConcurrentHashMap<>();

        this.activeScenarios = ConcurrentHashMap.newKeySet();
        this.scenarioPercentages = new ConcurrentHashMap<>();
        this.effectPercentages = new ConcurrentHashMap<>();

        loadDefaultEffects();

        for (Scenario scenario : Scenario.values()) {
            if (scenario.hasPercentage()) {
                scenarioPercentages.put(scenario, 100);
            }
        }
    }

    public void addPlayer(UUID playerUuid) {
        allPlayers.add(playerUuid);
        alivePlayers.add(playerUuid);
        playerScores.put(playerUuid, 0);
    }

    public void removePlayer(UUID playerUuid) {
        allPlayers.remove(playerUuid);
        alivePlayers.remove(playerUuid);
        playerScores.remove(playerUuid);
    }

    public boolean hasPlayer(UUID playerUuid) {
        return allPlayers.contains(playerUuid);
    }

    public Set<UUID> getPlayers() {
        return new HashSet<>(allPlayers);
    }

    public Set<UUID> getAlivePlayers() {
        return new HashSet<>(alivePlayers);
    }

    public int getPlayerCount() {
        return allPlayers.size();
    }

    public int getAlivePlayerCount() {
        return alivePlayers.size();
    }

    public void setPlayerAlive(UUID playerUuid, boolean alive) {
        if (alive) {
            alivePlayers.add(playerUuid);
        } else {
            alivePlayers.remove(playerUuid);
        }
    }

    public int getScore(UUID playerUuid) {
        return playerScores.getOrDefault(playerUuid, 0);
    }

    public void setScore(UUID playerUuid, int score) {
        playerScores.put(playerUuid, score);
    }

    public void addScore(UUID playerUuid, int points) {
        int currentScore = getScore(playerUuid);
        setScore(playerUuid, currentScore + points);
    }

    public Map<UUID, Integer> getAllScores() {
        return new HashMap<>(playerScores);
    }

    public void setData(String key, Object value) {
        gameData.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T getData(String key) {
        return (T) gameData.get(key);
    }

    public <T> T getData(String key, T defaultValue) {
        T value = getData(key);
        return value != null ? value : defaultValue;
    }

    public void removeData(String key) {
        gameData.remove(key);
    }

    public boolean isScenarioActive(Scenario scenario) {
        return activeScenarios.contains(scenario);
    }

    public void addScenario(Scenario scenario) {
        activeScenarios.add(scenario);
    }

    public void removeScenario(Scenario scenario) {
        activeScenarios.remove(scenario);
    }

    public Set<Scenario> getActiveScenarios() {
        return new HashSet<>(activeScenarios);
    }

    public int getScenarioPercentage(Scenario scenario) {
        return scenarioPercentages.getOrDefault(scenario, 100);
    }

    public void setScenarioPercentage(Scenario scenario, int percentage) {
        scenarioPercentages.put(scenario, percentage);
    }

    public double getScenarioMultiplier(Scenario scenario) {
        if (!isScenarioActive(scenario)) {
            return 1.0;
        }
        return getScenarioPercentage(scenario) / 100.0;
    }

    public void clearScenarios() {
        activeScenarios.clear();
        scenarioPercentages.clear();
    }

    private void loadDefaultEffects() {
        if (Settings.EFFECTS_FORCE_ENABLED) {
            effectPercentages.put(PotionEffectType.INCREASE_DAMAGE, Settings.EFFECTS_FORCE_PERCENTAGE);
        }
        if (Settings.EFFECTS_RESISTANCE_ENABLED) {
            effectPercentages.put(PotionEffectType.DAMAGE_RESISTANCE, Settings.EFFECTS_RESISTANCE_PERCENTAGE);
        }
        if (Settings.EFFECTS_SPEED_ENABLED) {
            effectPercentages.put(PotionEffectType.SPEED, Settings.EFFECTS_SPEED_PERCENTAGE);
        }
    }

    public void resetEffects() {
        effectPercentages.clear();
        loadDefaultEffects();
    }

    public int getEffectPercentage(PotionEffectType type) {
        return effectPercentages.getOrDefault(type, 20);
    }

    public void setEffectPercentage(PotionEffectType type, int percentage) {
        effectPercentages.put(type, percentage);
    }

    public int getEffectLevel(PotionEffectType type) {
        int percentage = getEffectPercentage(type);
        if (percentage == 0) return -1;
        return Math.max(0, (percentage / 20) - 1);
    }

    public boolean isEffectActive(PotionEffectType type) {
        return getEffectPercentage(type) > 0;
    }

    public void decrementCountdown() {
        if (countdown > 0) {
            countdown--;
        }
    }

    public void resetCountdown() {
        this.countdown = Settings.GAME_COUNTDOWN;
    }

    public void reset() {
        this.countdown = Settings.GAME_COUNTDOWN;
        this.maxPlayers = Settings.GAME_MAX_PLAYERS;
        this.isPaused = false;

        playerScores.clear();
        alivePlayers.clear();
        allPlayers.clear();
        gameData.clear();

        clearScenarios();
        resetEffects();
    }
}