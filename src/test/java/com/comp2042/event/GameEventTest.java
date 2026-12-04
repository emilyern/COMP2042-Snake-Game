
package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameEventTest {

    @Test
    void shouldPreserveEventInformation() {

        GameEvent event = new GameEvent(
                GameEventType.COIN_COLLECTED,
                25,
                CoinType.GOLD,
                GameState.RUNNING,
                false,
                false
        );

        assertEquals(GameEventType.COIN_COLLECTED, event.type());

        assertEquals(25, event.score());

        assertEquals(CoinType.GOLD, event.coinType());

        assertEquals(GameState.RUNNING, event.state());

        assertFalse(event.won());

        assertFalse(event.dead());
    }

    @Test
    void shouldSupportEventsWithoutCoinInformation() {

        GameEvent event = new GameEvent(
                GameEventType.GAME_WON,
                100,
                null,
                GameState.FINISHED,
                true,
                false
        );

        assertNull(event.coinType());

        assertEquals(100, event.score());

        assertTrue(event.won());

        assertFalse(event.dead());
    }

    @Test
    void shouldRejectNullEventType() {

        assertThrows(
                NullPointerException.class,
                () -> new GameEvent(
                        null,
                        0,
                        null,
                        GameState.READY,
                        false,
                        false
                )
        );
    }

    @Test
    void shouldRejectNullGameState() {

        assertThrows(
                NullPointerException.class,
                () -> new GameEvent(
                        GameEventType.SCORE_CHANGED,
                        5,
                        null,
                        null,
                        false,
                        false
                )
        );
    }

    @Test
    void shouldRequireCoinTypeForCollectionEvent() {

        assertThrows(
                NullPointerException.class,
                () -> new GameEvent(
                        GameEventType.COIN_COLLECTED,
                        5,
                        null,
                        GameState.RUNNING,
                        false,
                        false
                )
        );
    }

    @Test
    void shouldRejectUnexpectedCoinInformation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameEvent(
                        GameEventType.GAME_RESET,
                        0,
                        CoinType.NORMAL,
                        GameState.READY,
                        false,
                        false
                )
        );
    }

    @Test
    void shouldSupportValueBasedEquality() {

        GameEvent first = new GameEvent(
                GameEventType.SCORE_CHANGED,
                10,
                null,
                GameState.RUNNING,
                false,
                false
        );

        GameEvent second = new GameEvent(
                GameEventType.SCORE_CHANGED,
                10,
                null,
                GameState.RUNNING,
                false,
                false
        );

        assertNotSame(first, second);

        assertEquals(first, second);

        assertEquals(first.hashCode(), second.hashCode());
    }
}
