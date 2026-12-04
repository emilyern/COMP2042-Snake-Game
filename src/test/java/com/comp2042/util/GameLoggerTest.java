package com.comp2042.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class GameLoggerTest {

    private final List<LogRecord> records =
            new ArrayList<>();

    private Logger logger;

    @BeforeEach
    void setUp() {

        logger = Logger.getAnonymousLogger();

        logger.setUseParentHandlers(false);

        logger.setLevel(Level.ALL);

        Handler handler = new Handler() {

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

    @Test
    void shouldCreateLoggerWithCorrectClassName() {

        Logger result = GameLogger.getLogger(
                GameLoggerTest.class
        );

        assertEquals(
                GameLoggerTest.class.getName(),
                result.getName()
        );
    }

    @Test
    void shouldRejectNullLoggerOwner() {

        assertThrows(
                NullPointerException.class,
                () -> GameLogger.getLogger(null)
        );
    }

    @Test
    void shouldLogInformationalMessage() {

        GameLogger.info(
                logger,
                "Game session started"
        );

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.INFO,
                record.getLevel()
        );

        assertEquals(
                "Game session started",
                record.getMessage()
        );
    }

    @Test
    void shouldLogWarningWithOriginalCause() {

        IllegalStateException cause =
                new IllegalStateException(
                        "Placement unavailable"
                );

        GameLogger.warning(
                logger,
                "Coin placement exhausted",
                cause
        );

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.WARNING,
                record.getLevel()
        );

        assertEquals(
                "Coin placement exhausted",
                record.getMessage()
        );

        assertSame(
                cause,
                record.getThrown()
        );
    }

    @Test
    void shouldLogErrorWithOriginalCause() {

        RuntimeException cause =
                new RuntimeException(
                        "Resource loading failed"
                );

        GameLogger.error(
                logger,
                "Unable to initialise application",
                cause
        );

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.SEVERE,
                record.getLevel()
        );

        assertEquals(
                "Unable to initialise application",
                record.getMessage()
        );

        assertSame(
                cause,
                record.getThrown()
        );
    }
}