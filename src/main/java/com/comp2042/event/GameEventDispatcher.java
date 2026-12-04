
package com.comp2042.event;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public final class GameEventDispatcher {

    // R13 - Group observers by their subscribed event type.
    private final Map<GameEventType, Set<GameEventListener>>
            listeners = new EnumMap<>(GameEventType.class);

    // R13 - Register an observer for a specific event.
    public boolean subscribe(
            GameEventType type,
            GameEventListener listener) {

        Objects.requireNonNull(type, "Event type must not be null");

        Objects.requireNonNull(listener, "Listener must not be null");

        return listeners.computeIfAbsent(
                type,
                key -> new LinkedHashSet<>()
        ).add(listener);
    }

    // R13 - Remove an existing subscription.
    public boolean unsubscribe(
            GameEventType type,
            GameEventListener listener) {

        Objects.requireNonNull(type, "Event type must not be null");

        Objects.requireNonNull(listener, "Listener must not be null");

        Set<GameEventListener> registered =
                listeners.get(type);

        if (registered == null) {

            return false;
        }

        boolean removed = registered.remove(listener);

        if (registered.isEmpty()) {

            listeners.remove(type);
        }

        return removed;
    }

    // R13 - Notify observers synchronously.
    public void publish(GameEvent event) {

        Objects.requireNonNull(event, "Event must not be null");

        Set<GameEventListener> registered =
                listeners.get(event.type());

        if (registered == null) {

            return;
        }

        // Use a snapshot so that subscriptions can be
        // changed safely during event notification.
        for (GameEventListener listener
                : List.copyOf(registered)) {

            listener.onGameEvent(event);
        }
    }

    // R13 - Query the number of registered observers.
    public int listenerCount(GameEventType type) {

        Objects.requireNonNull(type, "Event type must not be null");

        Set<GameEventListener> registered =
                listeners.get(type);

        return registered == null
                ? 0
                : registered.size();
    }

    // R13 - Remove all session subscriptions.
    public void clear() {

        listeners.clear();
    }
}
