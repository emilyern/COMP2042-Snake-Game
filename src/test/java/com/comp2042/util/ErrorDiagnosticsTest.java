package com.comp2042.util;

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

class ErrorDiagnosticsTest {

    private static final String MISSING_RESOURCE =
            "/resources/views/res/r16-missing-resource.png";

    private final Logger logger =
            GameLogger.getLogger(ResourceLoader.class);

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
    void shouldLogMissingResourceWithOriginalException() {

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> ResourceLoader.requireUrl(
                                MISSING_RESOURCE
                        )
                );

        assertEquals(
                "Required resource not found: "
                        + MISSING_RESOURCE,
                exception.getMessage()
        );

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.WARNING,
                record.getLevel()
        );

        assertEquals(
                exception.getMessage(),
                record.getMessage()
        );

        assertSame(
                exception,
                record.getThrown()
        );
    }

    @Test
    void shouldReportMissingImageWithoutDuplicatedLogging() {

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> ResourceLoader.loadImage(
                                MISSING_RESOURCE
                        )
                );

        assertEquals(
                "Required resource not found: "
                        + MISSING_RESOURCE,
                exception.getMessage()
        );

        assertEquals(1, records.size());

        LogRecord record = records.get(0);

        assertEquals(
                Level.WARNING,
                record.getLevel()
        );

        assertSame(
                exception,
                record.getThrown()
        );
    }
}