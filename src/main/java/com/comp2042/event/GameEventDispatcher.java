package com.comp2042.event;

import com.comp2042.util.GameLogger;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Logger;

/**
 * R13 - Manages event subscriptions and dispatches
 * gameplay notifications to registered observers.
 *
 * <p>Listeners subscribe to individual event types.
 * Duplicate subscriptions for the same event type
 * are prevented using sets.</p>
 *
 * <p>Notifications are delivered synchronously in
 * listener registration order.</p>
 *
 * <p>A stable snapshot of registered listeners is used
 * during publication, allowing subscription changes
 * without modifying the collection being iterated.</p>
 *
 * <p>R16 - Listener runtime failures are logged and
 * rethrown, preserving the existing fail-fast contract.</p>
 *
 * <p>This dispatcher does not provide synchronisation
 * for concurrent access from multiple threads.</p>
 *
 * @see GameEvent
 * @see GameEventListener
 * @see GameEventPublisher
 */
public final class GameEventDispatcher {

    // R16 - Centralised event failure diagnostics.

    /** Logger for gameplay event listener failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(
                    GameEventDispatcher.class
            );

    /** Registered listeners grouped by gameplay event type. */
    private final Map<GameEventType, Set<GameEventListener>>
            listeners = new EnumMap<>(GameEventType.class);

    /**
     * Registers a listener for a specified event type.
     *
     * <p>Creates an ordered listener set when the event
     * type does not already have registered observers.</p>
     *
     * <p>Registering the same listener for the same
     * event type more than once does not create
     * duplicate notifications.</p>
     *
     * @param type the event type to observe
     * @param listener the observer receiving notifications
     * @return {@code true} if a new subscription was added;
     *         otherwise {@code false}
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Removes a listener's subscription to an event type.
     *
     * <p>Removes the event type from the subscription map
     * when it no longer has registered listeners.</p>
     *
     * <p>Subscriptions to other event types remain unchanged.</p>
     *
     * @param type the subscribed event type
     * @param listener the observer to unsubscribe
     * @return {@code true} if an existing subscription
     *         was removed; otherwise {@code false}
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Publishes an event to its registered listeners.
     *
     * <p>Listeners are notified synchronously using a
     * snapshot of the registered listener collection.</p>
     *
     * <p>Subscription changes made during a callback
     * do not alter the current notification snapshot.</p>
     *
     * <p>If a listener throws a runtime exception,
     * the failure is logged and rethrown immediately.
     * Remaining listeners are not notified for that
     * publication.</p>
     *
     * <p>Events without registered listeners are ignored.</p>
     *
     * @param event the gameplay event to publish
     * @throws NullPointerException if the event is null
     * @throws RuntimeException if a listener throws a runtime exception
     */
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

    /**
     * Returns the number of listeners registered
     * for a specified gameplay event type.
     *
     * @param type the event type to inspect
     * @return the number of registered listeners,
     *         or zero when none are registered
     * @throws NullPointerException if the event type is null
     */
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

    /**
     * Removes all registered gameplay event subscriptions.
     *
     * <p>A publication already iterating over a listener
     * snapshot is not interrupted by this operation.</p>
     */
    public void clear() {

        listeners.clear();
    }
}