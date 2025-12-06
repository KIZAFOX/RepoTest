package fr.leagueuhc.uhc.api.champions;

import fr.leagueuhc.uhc.util.ClassScanner;
import lombok.Getter;
import lombok.extern.java.Log;

import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

@Log
public final class ChampionRegistry {

    private static final Map<String, Champion> CHAMPIONS = new ConcurrentHashMap<>();

    @Getter
    private static volatile boolean initialized = false;

    private ChampionRegistry() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static synchronized void initialize(String basePackage) {
        if (initialized) {
            log.warning("ChampionRegistry already initialized!");
            return;
        }

        long startTime = System.currentTimeMillis();
        int loadedCount = 0;

        try {
            List<Class<?>> classes = ClassScanner.findClasses(basePackage);

            for (Class<?> clazz : classes) {
                if (!isValidChampionClass(clazz)) {
                    continue;
                }

                try {
                    Champion champion = (Champion) clazz.getDeclaredConstructor().newInstance();
                    register(champion);
                    loadedCount++;

                    log.info("✓ Registered champion: " + champion.getName());
                } catch (Exception e) {
                    log.log(Level.SEVERE, "Failed to load champion: " + clazz.getName(), e);
                }
            }

            initialized = true;
            long duration = System.currentTimeMillis() - startTime;

            log.info(String.format("Successfully loaded %d champion(s) in %dms", loadedCount, duration));

        } catch (Exception e) {
            log.log(Level.SEVERE, "Critical error during champion initialization", e);
            throw new RuntimeException("Failed to initialize ChampionRegistry", e);
        }
    }

    public static void register(Champion champion) {
        if (champion == null) {
            throw new IllegalArgumentException("Champion cannot be null");
        }

        String key = champion.getName().toLowerCase(Locale.ROOT);

        if (CHAMPIONS.containsKey(key)) {
            log.warning("Champion " + champion.getName() + " is already registered. Overwriting...");
        }

        CHAMPIONS.put(key, champion);
    }

    public static Champion getChampion(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        return CHAMPIONS.get(name.toLowerCase(Locale.ROOT));
    }

    public static boolean hasChampion(String name) {
        return getChampion(name) != null;
    }

    public static Collection<Champion> getChampions() {
        return Collections.unmodifiableCollection(CHAMPIONS.values());
    }

    public static int getChampionCount() {
        return CHAMPIONS.size();
    }

    public static List<String> getChampionNames() {
        List<String> names = new ArrayList<>(CHAMPIONS.size());

        for (Champion champion : CHAMPIONS.values()) {
            names.add(champion.getName());
        }

        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);
        return Collections.unmodifiableList(names);
    }

    public static List<Champion> getChampionsByRole(Champion.ChampionRole role) {
        List<Champion> filtered = new ArrayList<>();

        for (Champion champion : CHAMPIONS.values()) {
            if (champion.getRole() == role) {
                filtered.add(champion);
            }
        }

        return filtered;
    }

    public static List<Champion> getChampionsByDifficulty(Champion.ChampionDifficulty difficulty) {
        List<Champion> filtered = new ArrayList<>();

        for (Champion champion : CHAMPIONS.values()) {
            if (champion.getDifficulty() == difficulty) {
                filtered.add(champion);
            }
        }

        return filtered;
    }

    public static synchronized void reset() {
        CHAMPIONS.clear();
        initialized = false;
        log.info("ChampionRegistry has been reset");
    }

    private static boolean isValidChampionClass(Class<?> clazz) {
        return Champion.class.isAssignableFrom(clazz)
                && !clazz.equals(Champion.class)
                && !Modifier.isAbstract(clazz.getModifiers())
                && !Modifier.isInterface(clazz.getModifiers());
    }

    public static void printStats() {
        log.info("=== Champion Registry Stats ===");
        log.info("Total Champions: " + getChampionCount());

        for (Champion.ChampionRole role : Champion.ChampionRole.values()) {
            int count = getChampionsByRole(role).size();
            log.info("  " + role.getDisplayName() + ": " + count);
        }

        log.info("===============================");
    }
}