package fr.leagueuhc.uhc.api.champions.abilities;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AbilityCooldown {

    private static final Map<UUID, Map<String, Long>> COOLDOWNS = new ConcurrentHashMap<>();

    private AbilityCooldown() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static boolean isOnCooldown(UUID playerId, String abilityName) {
        Map<String, Long> playerCooldowns = COOLDOWNS.get(playerId);

        if (playerCooldowns == null) {
            return false;
        }

        Long endTime = playerCooldowns.get(abilityName);

        if (endTime == null) {
            return false;
        }

        if (System.currentTimeMillis() >= endTime) {
            playerCooldowns.remove(abilityName);
            return false;
        }

        return true;
    }

    public static void setCooldown(UUID playerId, String abilityName, int ticks) {
        long endTime = System.currentTimeMillis() + (ticks * 50L);

        COOLDOWNS.computeIfAbsent(playerId, k -> new HashMap<>())
                .put(abilityName, endTime);
    }

    public static long getRemaining(UUID playerId, String abilityName) {
        Map<String, Long> playerCooldowns = COOLDOWNS.get(playerId);

        if (playerCooldowns == null) {
            return 0;
        }

        Long endTime = playerCooldowns.get(abilityName);

        if (endTime == null) {
            return 0;
        }

        long remaining = endTime - System.currentTimeMillis();
        return Math.max(0, remaining);
    }

    public static int getRemainingSeconds(UUID playerId, String abilityName) {
        return (int) Math.ceil(getRemaining(playerId, abilityName) / 1000.0);
    }

    public static void removeCooldown(UUID playerId, String abilityName) {
        Map<String, Long> playerCooldowns = COOLDOWNS.get(playerId);

        if (playerCooldowns != null) {
            playerCooldowns.remove(abilityName);

            if (playerCooldowns.isEmpty()) {
                COOLDOWNS.remove(playerId);
            }
        }
    }

    public static void clearPlayer(UUID playerId) {
        COOLDOWNS.remove(playerId);
    }

    public static void clearAll() {
        COOLDOWNS.clear();
    }

    public static Map<String, Long> getPlayerCooldowns(UUID playerId) {
        Map<String, Long> playerCooldowns = COOLDOWNS.get(playerId);
        return playerCooldowns != null
                ? new HashMap<>(playerCooldowns)
                : new HashMap<>();
    }

    public static void reduceCooldown(UUID playerId, String abilityName, int ticks) {
        Map<String, Long> playerCooldowns = COOLDOWNS.get(playerId);

        if (playerCooldowns == null) {
            return;
        }

        Long endTime = playerCooldowns.get(abilityName);

        if (endTime == null) {
            return;
        }

        long reduction = ticks * 50L;
        long newEndTime = endTime - reduction;

        if (newEndTime <= System.currentTimeMillis()) {
            playerCooldowns.remove(abilityName);
        } else {
            playerCooldowns.put(abilityName, newEndTime);
        }
    }

    public static void cleanup() {
        long now = System.currentTimeMillis();

        COOLDOWNS.values().forEach(playerCooldowns ->
                playerCooldowns.entrySet().removeIf(entry -> entry.getValue() <= now)
        );

        COOLDOWNS.entrySet().removeIf(entry -> entry.getValue().isEmpty());
    }
}