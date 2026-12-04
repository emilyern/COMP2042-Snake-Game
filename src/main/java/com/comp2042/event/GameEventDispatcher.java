package com.comp2042.event;

import com.comp2042.util.GameLogger;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

public final class GameEventDispatcher {

    // R16 - Centralised event failure diagnostics.
    private static final Logger LOGGER =
            GameLogger.getLogger(
                    GameEventDispatcher.class
            );

    private final Map<GameEventType, Set<GameEventListener>>
            listeners = new EnumMap<>(GameEventType.class);

    public boolean subscribe(
            GameEventType type,
            GameEventListener listener) {

        Objects.requireNonNull(
                type,
                "Event type must not be null"
        );

        Objects.requireNonNull(
                listener,
                "Listener must not be null"
        );

        return listeners.computeIfAbsent(
                type,
                key -> new LinkedHashSet<>()
        ).add(listener);
    }

    public boolean unsubscribe(
            GameEventType type,
            GameEventListener listener) {

        Objects.requireNonNull(
                type,
                "Event type must not be null"
        );

        Objects.requireNonNull(
                listener,
                "Listener must not be null"
        );

        Set<GameEventListener> registered =
                listeners.get(type);

        if (registered == null) {

            return false;
        }

        boolean removed =
                registered.remove(listener);

        if (registered.isEmpty()) {

            listeners.remove(type);
        }

        return removed;
    }

    public void publish(GameEvent event) {

        Objects.requireNonNull(
                event,
                "Event must not be null"
        );

        Set<GameEventListener> registered =
                listeners.get(event.type());

        if (registered == null) {

            return;
        }

        // R13 - Stable snapshot of registered observers.
        for (GameEventListener listener
                : List.copyOf(registered)) {

            try {

                listener.onGameEvent(event);

            } catch (RuntimeException exception) {

                // R16 - Report observer failures with context.
                GameLogger.error(
                        LOGGER,
                        "Event listener failed for event: "
                                + event.type()
                                + ", listener: "
                                + listener.getClass().getName(),
                        exception
                );

                // Preserve the R13 fail-fast exception contract.
                throw exception;
            }
        }
    }

    public int listenerCount(GameEventType type) {

        Objects.requireNonNull(
                type,
                "Event type must not be null"
        );

        Set<GameEventListener> registered =
                listeners.get(type);

        return registered == null
                ? 0
                : registered.size();
    }

    public void clear() {

        listeners.clear();
    }
}