package com.comp2042.event;

// R13 - Common Observer interface.

/**
 * Defines the common observer contract for gameplay events.
 *
 * <p>Implementations receive immutable gameplay
 * notifications through {@link GameEvent}.</p>
 *
 * <p>As a functional interface, listeners can be
 * implemented using classes, lambda expressions
 * or method references.</p>
 *
 * <p>This abstraction allows event publishers and
 * dispatchers to operate independently of concrete
 * presentation, audio or other event consumers.</p>
 *
 * @see GameEvent
 * @see GameEventDispatcher
 */
@FunctionalInterface
public interface GameEventListener {

    /**
     * Receives a published gameplay notification.
     *
     * @param event the gameplay event being delivered
     */
    void onGameEvent(GameEvent event);
}