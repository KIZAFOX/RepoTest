package fr.leagueuhc.uhc.game.player;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import fr.leagueuhc.uhc.game.GameManager;

import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class GamePlayerManager {
    private final GameManager gameManager;
    private final Map<UUID, GamePlayer> players = new ConcurrentHashMap<>();
    private final Cache<UUID, GamePlayer> cache = CacheBuilder.newBuilder()
            .expireAfterAccess(30, TimeUnit.MINUTES)
            .maximumSize(1000)
            .build();

    public GamePlayerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public GamePlayer getOrCreate(Player player) {
        return players.computeIfAbsent(player.getUniqueId(), uuid -> new GamePlayer(player));
    }

    public GamePlayer getGamePlayer(UUID uuid) {
        return players.get(uuid);
    }

    public void removePlayer(UUID uuid) {
        players.remove(uuid);
    }

    public Collection<GamePlayer> getAll() {
        return Collections.unmodifiableCollection(players.values());
    }

    public void clear() {
        players.clear();
        cache.invalidateAll();
    }
}