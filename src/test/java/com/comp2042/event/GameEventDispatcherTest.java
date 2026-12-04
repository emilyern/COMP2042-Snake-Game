
package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameEventDispatcherTest {

    private final GameEventDispatcher dispatcher =
            new GameEventDispatcher();

    private final List<GameEvent> received =
            new ArrayList<>();

    @Test
    void shouldNotifyRegisteredListener() {

        GameEvent event = createScoreEvent();

        assertTrue(
                dispatcher.subscribe(
                        GameEventType.SCORE_CHANGED,
                        received::add
                )
        );

        dispatcher.publish(event);

        assertEquals(List.of(event), received);

        assertSame(event, received.get(0));

        assertEquals(
                1,
                dispatcher.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    @Test
    void shouldNotifyListenersInRegistrationOrder() {

        List<String> actions = new ArrayList<>();

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> actions.add("first")
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> actions.add("second")
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> actions.add("third")
        );

        dispatcher.publish(createScoreEvent());

        assertEquals(
                List.of("first", "second", "third"),
                actions
        );
    }

    @Test
    void shouldNotifyOnlyMatchingEventListeners() {

        dispatcher.subscribe(
                GameEventType.GAME_WON,
                received::add
        );

        dispatcher.publish(createScoreEvent());

        assertTrue(received.isEmpty());
    }

    @Test
    void shouldPreventDuplicateSubscriptions() {

        GameEventListener listener = received::add;

        assertTrue(
                dispatcher.subscribe(
                        GameEventType.SCORE_CHANGED,
                        listener
                )
        );

        assertFalse(
                dispatcher.subscribe(
                        GameEventType.SCORE_CHANGED,
                        listener
                )
        );

        dispatcher.publish(createScoreEvent());

        assertEquals(1, received.size());

        assertEquals(
                1,
                dispatcher.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    @Test
    void shouldRemoveRegisteredListener() {

        GameEventListener listener = received::add;

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                listener
        );

        assertTrue(
                dispatcher.unsubscribe(
                        GameEventType.SCORE_CHANGED,
                        listener
                )
        );

        dispatcher.publish(createScoreEvent());

        assertTrue(received.isEmpty());

        assertEquals(
                0,
                dispatcher.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    @Test
    void shouldHandleUnregisteredListenerRemoval() {

        GameEventListener first = received::add;

        GameEventListener second = event -> {
        };

        assertFalse(
                dispatcher.unsubscribe(
                        GameEventType.SCORE_CHANGED,
                        first
                )
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                first
        );

        assertFalse(
                dispatcher.unsubscribe(
                        GameEventType.SCORE_CHANGED,
                        second
                )
        );

        dispatcher.publish(createScoreEvent());

        assertEquals(1, received.size());
    }

    @Test
    void shouldAllowPublishingWithoutListeners() {

        assertDoesNotThrow(
                () -> dispatcher.publish(createScoreEvent())
        );

        assertEquals(
                0,
                dispatcher.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    @Test
    void shouldSupportIndependentEventSubscriptions() {

        GameEventListener listener = received::add;

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                listener
        );

        dispatcher.subscribe(
                GameEventType.COIN_COLLECTED,
                listener
        );

        GameEvent scoreEvent = createScoreEvent();

        GameEvent coinEvent = new GameEvent(
                GameEventType.COIN_COLLECTED,
                15,
                CoinType.GOLD,
                GameState.RUNNING,
                false,
                false
        );

        dispatcher.publish(scoreEvent);

        dispatcher.publish(coinEvent);

        assertEquals(
                List.of(scoreEvent, coinEvent),
                received
        );

        dispatcher.unsubscribe(
                GameEventType.SCORE_CHANGED,
                listener
        );

        dispatcher.publish(scoreEvent);

        dispatcher.publish(coinEvent);

        assertEquals(
                List.of(scoreEvent, coinEvent, coinEvent),
                received
        );
    }

    @Test
    void shouldAllowListenerRemovalDuringNotification() {

        List<String> actions = new ArrayList<>();

        GameEventListener second =
                event -> actions.add("second");

        GameEventListener first = event -> {

            actions.add("first");

            dispatcher.unsubscribe(
                    GameEventType.SCORE_CHANGED,
                    second
            );
        };

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                first
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                second
        );

        // Both listeners belong to the current snapshot.
        dispatcher.publish(createScoreEvent());

        assertEquals(
                List.of("first", "second"),
                actions
        );

        actions.clear();

        // The removed listener is excluded next time.
        dispatcher.publish(createScoreEvent());

        assertEquals(
                List.of("first"),
                actions
        );
    }

    @Test
    void shouldAllowListenerRegistrationDuringNotification() {

        List<String> actions = new ArrayList<>();

        GameEventListener second =
                event -> actions.add("second");

        GameEventListener first = event -> {

            actions.add("first");

            dispatcher.subscribe(
                    GameEventType.SCORE_CHANGED,
                    second
            );
        };

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                first
        );

        dispatcher.publish(createScoreEvent());

        assertEquals(
                List.of("first"),
                actions
        );

        actions.clear();

        dispatcher.publish(createScoreEvent());

        assertEquals(
                List.of("first", "second"),
                actions
        );
    }

    @Test
    void shouldClearAllSubscriptions() {

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                received::add
        );

        dispatcher.subscribe(
                GameEventType.GAME_WON,
                received::add
        );

        dispatcher.clear();

        for (GameEventType type : GameEventType.values()) {

            assertEquals(
                    0,
                    dispatcher.listenerCount(type)
            );
        }

        dispatcher.publish(createScoreEvent());

        assertTrue(received.isEmpty());
    }

    @Test
    void shouldKeepDispatcherInstancesIndependent() {

        GameEventDispatcher second =
                new GameEventDispatcher();

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                received::add
        );

        second.publish(createScoreEvent());

        assertTrue(received.isEmpty());

        dispatcher.publish(createScoreEvent());

        assertEquals(1, received.size());

        assertEquals(
                0,
                second.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    @Test
    void shouldRejectNullArguments() {

        GameEventListener listener = received::add;

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.subscribe(null, listener)
        );

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.subscribe(
                        GameEventType.SCORE_CHANGED,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.unsubscribe(null, listener)
        );

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.unsubscribe(
                        GameEventType.SCORE_CHANGED,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.publish(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> dispatcher.listenerCount(null)
        );
    }

    @Test
    void shouldPropagateListenerExceptions() {

        IllegalStateException expected =
                new IllegalStateException("Observer failed");

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> {
                    throw expected;
                }
        );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> dispatcher.publish(createScoreEvent())
                );

        assertSame(expected, actual);
    }

    private GameEvent createScoreEvent() {

        return new GameEvent(
                GameEventType.SCORE_CHANGED,
                5,
                null,
                GameState.RUNNING,
                false,
                false
        );
    }
}
