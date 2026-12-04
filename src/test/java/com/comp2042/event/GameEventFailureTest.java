package com.comp2042.event;

import com.comp2042.model.GameState;
import com.comp2042.util.GameLogger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class GameEventFailureTest {

    private final GameEventDispatcher dispatcher =
            new GameEventDispatcher();

    private final Logger logger =
            GameLogger.getLogger(
                    GameEventDispatcher.class
            );

    private final List<LogRecord> records =
            new ArrayList<>();

    private Level previousLevel;

    private boolean previousParentHandlers;

    private Handler handler;

    @BeforeEach
    void setUp() {

        previousLevel = logger.getLevel();

        previousParentHandlers =
                logger.getUseParentHandlers();

        logger.setLevel(Level.ALL);

        logger.setUseParentHandlers(false);

        handler = new Handler() {

            @Override
            public void publish(LogRecord record) {

                records.add(record);
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        };

        handler.setLevel(Level.ALL);

        logger.addHandler(handler);
    }

    @AfterEach
    void tearDown() {

        logger.removeHandler(handler);

        handler.close();

        logger.setLevel(previousLevel);

        logger.setUseParentHandlers(
                previousParentHandlers
        );
    }

    @Test
    void shouldLogAndPropagateOriginalListenerException() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Observer failed"
                );

        GameEventListener listener = event -> {

            throw expected;
        };

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                listener
        );

        IllegalStateException actual =
                assertThrows(
                        IllegalStateException.class,
                        () -> dispatcher.publish(
                                createEvent()
                        )
                );

        assertSame(expected, actual);

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.SEVERE,
                record.getLevel()
        );

        assertTrue(
                record.getMessage().contains(
                        "SCORE_CHANGED"
                )
        );

        assertTrue(
                record.getMessage().contains(
                        listener.getClass().getName()
                )
        );

        assertSame(
                expected,
                record.getThrown()
        );
    }

    @Test
    void shouldPreserveFailFastNotificationBehaviour() {

        List<String> actions =
                new ArrayList<>();

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> actions.add("first")
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> {

                    actions.add("second");

                    throw new IllegalStateException(
                            "Second listener failed"
                    );
                }
        );

        dispatcher.subscribe(
                GameEventType.SCORE_CHANGED,
                event -> actions.add("third")
        );

        assertThrows(
                IllegalStateException.class,
                () -> dispatcher.publish(createEvent())
        );

        assertEquals(
                List.of("first", "second"),
                actions
        );

        assertEquals(
                3,
                dispatcher.listenerCount(
                        GameEventType.SCORE_CHANGED
                )
        );

        assertEquals(
                1,
                records.size()
        );
    }

    private GameEvent createEvent() {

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