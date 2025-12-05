package fr.leagueuhc.uhc.api.champions;

import fr.leagueuhc.uhc.config.Messages;
import fr.leagueuhc.uhc.game.player.GamePlayer;
import org.bukkit.entity.Player;

import java.util.*;

public final class ChampionAssignment {

    private ChampionAssignment() {} // Prevent instantiation

    public static void assignChampionsFromRegistry(List<Player> players) {
        if (players == null || players.isEmpty()) {
            return;
        }

        List<Champion> availableChampions = new ArrayList<>(ChampionRegistry.getChampions());

        if (availableChampions.isEmpty()) {
            players.forEach(p -> p.sendMessage(Messages.get("champions.no-champion")));
            return;
        }

        assignChampionsRandomly(players, availableChampions);
    }

    /**
     * Assigne aléatoirement des champions depuis une liste fournie
     */
    public static void assignChampionsRandomly(List<Player> players, List<Champion> availableChampions) {
        if (players == null || players.isEmpty()) {
            return;
        }

        if (availableChampions == null || availableChampions.isEmpty()) {
            players.forEach(p -> p.sendMessage(Messages.get("champions.no-champion")));
            return;
        }

        // Mélanger les listes
        List<Player> shuffledPlayers = new ArrayList<>(players);
        List<Champion> shuffledChampions = new ArrayList<>(availableChampions);

        Collections.shuffle(shuffledPlayers);
        Collections.shuffle(shuffledChampions);

        int championsCount = shuffledChampions.size();
        int playersCount = shuffledPlayers.size();

        for (int i = 0; i < playersCount; i++) {
            Player player = shuffledPlayers.get(i);
            GamePlayer gamePlayer = GamePlayer.get(player);

            if (gamePlayer == null) {
                gamePlayer = new GamePlayer(player);
            }

            if (i < championsCount) {
                Champion champion = shuffledChampions.get(i);
                gamePlayer.assignChampion(champion);

                player.sendMessage(Messages.get("champions.assignment-title"));
                player.sendMessage(Messages.get("champions.assignment-champion", "champion", champion.getName()));
                player.sendMessage(Messages.get("champions.assignment-title"));
            } else {
                player.sendMessage(Messages.get("champions.assignment-title"));
                player.sendMessage(Messages.get("champions.no-champion"));
                player.sendMessage(Messages.get("champions.no-champion-warning"));
                player.sendMessage(Messages.get("champions.assignment-title"));
            }
        }

        int assignedCount = Math.min(playersCount, championsCount);
        int unassignedCount = Math.max(0, playersCount - championsCount);

        String message = Messages.get("champions.assignment-count",
                "assigned", assignedCount,
                "total", playersCount);

        if (unassignedCount > 0) {
            message += " " + Messages.get("champions.unassigned-warning",
                    "unassigned", unassignedCount);
        }

        String finalMessage = message;
        players.forEach(p -> p.sendMessage(finalMessage));
    }

    public static boolean assignChampion(Player player, Champion champion) {
        if (player == null || champion == null) {
            return false;
        }

        GamePlayer gamePlayer = GamePlayer.get(player);
        if (gamePlayer == null) {
            gamePlayer = new GamePlayer(player);
        }

        gamePlayer.assignChampion(champion);
        player.sendMessage(Messages.getChampionAssigned(champion.getName()));
        return true;
    }

    public static boolean assignChampionByName(Player player, String championName) {
        Champion champion = ChampionRegistry.getChampion(championName);

        if (champion == null) {
            player.sendMessage(Messages.get("champions.not-found", "champion", championName));
            return false;
        }

        return assignChampion(player, champion);
    }

    public static boolean hasChampion(Player player) {
        GamePlayer gamePlayer = GamePlayer.get(player);
        return gamePlayer != null && gamePlayer.getChampion() != null;
    }

    public static Champion getChampion(Player player) {
        GamePlayer gamePlayer = GamePlayer.get(player);
        return gamePlayer != null ? gamePlayer.getChampion() : null;
    }

    public static void removeChampion(Player player) {
        GamePlayer gamePlayer = GamePlayer.get(player);

        if (gamePlayer != null) {
            gamePlayer.setChampion(null);
            player.sendMessage(Messages.get("champions.removed"));
        }
    }

    public static Map<UUID, Champion> getAssignedChampions(List<Player> players) {
        Map<UUID, Champion> assigned = new HashMap<>();

        for (Player player : players) {
            Champion champion = getChampion(player);
            if (champion != null) {
                assigned.put(player.getUniqueId(), champion);
            }
        }

        return assigned;
    }
}