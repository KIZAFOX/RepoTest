package fr.leagueuhc.uhc.game.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class GameEventBus {

    private static final GameEventBus INSTANCE = new GameEventBus();

    private final Map<Class<?>, List<Consumer<?>>> listeners;

    private GameEventBus() {
        this.listeners = new ConcurrentHashMap<>();
    }

    public <T> void subscribe(Class<T> eventType, Consumer<T> listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    public <T> void unsubscribe(Class<T> eventType, Consumer<T> listener) {
        List<Consumer<?>> consumers = listeners.get(eventType);
        if (consumers != null) {
            consumers.remove(listener);
        }
    }

    @SuppressWarnings("unchecked")
    public <T> void publish(T event) {
        List<Consumer<?>> consumers = listeners.get(event.getClass());

        if (consumers != null) {
            for (Consumer<?> consumer : new ArrayList<>(consumers)) {
                try {
                    ((Consumer<T>) consumer).accept(event);
                } catch (Exception e) {
                    System.err.println("Error in event listener: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
    }

    public void clear() {
        listeners.clear();
    }

    public static GameEventBus getInstance() {
        return INSTANCE;
    }
}