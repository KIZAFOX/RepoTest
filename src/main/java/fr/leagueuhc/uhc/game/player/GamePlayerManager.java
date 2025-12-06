package fr.leagueuhc.uhc.game.player;

import fr.leagueuhc.uhc.game.GameManager;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GamePlayerManager {

    private final GameManager gameManager;
    private final Map<UUID, GamePlayer> players = new ConcurrentHashMap<>();

    public GamePlayerManager(GameManager gameManager) {
        this.gameManager = gameManager;
    }

    public GamePlayer getOrCreate(Player player) {
        return players.computeIfAbsent(
                player.getUniqueId(),
                uuid -> new GamePlayer(player)
        );
    }

    public GamePlayer getGamePlayer(UUID uuid) {
        return players.get(uuid);
    }

    public GamePlayer getGamePlayer(Player player) {
        return getGamePlayer(player.getUniqueId());
    }

    public boolean hasPlayer(UUID uuid) {
        return players.containsKey(uuid);
    }

    public void removePlayer(UUID uuid) {
        GamePlayer gamePlayer = players.remove(uuid);
        if (gamePlayer != null) {
            if (gamePlayer.hasChampion()) {
                gamePlayer.getChampion().onRemove(gamePlayer.getPlayer());
            }
        }
    }

    public Collection<GamePlayer> getAll() {
        return Collections.unmodifiableCollection(players.values());
    }

    public Collection<GamePlayer> getAlivePlayers() {
        List<GamePlayer> alive = new ArrayList<>();
        for (GamePlayer gp : players.values()) {
            if (gp.isAlive()) {
                alive.add(gp);
            }
        }
        return alive;
    }

    public int getPlayerCount() {
        return players.size();
    }

    public int getAliveCount() {
        return (int) players.values().stream()
                .filter(GamePlayer::isAlive)
                .count();
    }

    public void clear() {
        players.values().forEach(gp -> {
            if (gp.hasChampion()) {
                gp.getChampion().onRemove(gp.getPlayer());
            }
        });
        players.clear();
    }

    public void resetAllStats() {
        players.values().forEach(GamePlayer::resetStats);
    }
}