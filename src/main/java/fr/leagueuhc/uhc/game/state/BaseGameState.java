package fr.leagueuhc.uhc.game.state;

import fr.leagueuhc.uhc.LeagueUHC;
import fr.leagueuhc.uhc.config.Settings;
import lombok.Getter;
import org.bukkit.Bukkit;

/**
 * Classe de base abstraite pour tous les états du jeu
 * Fournit des méthodes utilitaires communes
 */
@Getter
public abstract class BaseGameState implements IGameState {

    protected final String name;
    protected final LeagueUHC plugin;

    public BaseGameState(String name, LeagueUHC plugin) {
        this.name = name;
        this.plugin = plugin;
    }

    /**
     * Broadcast un message à tous les joueurs
     */
    protected void broadcast(String message) {
        Bukkit.getOnlinePlayers().forEach(p -> p.sendMessage(message));
    }

    /**
     * Log un changement d'état si le debug est activé
     */
    protected void logStateChange(String from, String to) {
        if (Settings.DEBUG_LOG_STATE_CHANGES) {
            plugin.getLogger().info("State transition: " + from + " → " + to);
        }
    }

    @Override
    public String getName() {
        return name;
    }
}