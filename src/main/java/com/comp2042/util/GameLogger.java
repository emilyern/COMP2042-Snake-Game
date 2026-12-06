package com.comp2042.util;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

// R16 - Centralised application logging.

/**
 * Provides centralised logging utilities for the application.
 *
 * <p>Uses the standard Java logging framework to report
 * informational messages, warnings and severe errors.</p>
 *
 * <p>Loggers are identified by their owning class, allowing
 * diagnostic messages to identify the originating component.</p>
 *
 * <p>Centralising logging operations promotes consistent
 * diagnostic reporting and preserves exception causes
 * when failures occur.</p>
 *
 * @see Logger
 * @see Level
 */
public final class GameLogger {

    /**
     * Prevents instantiation of this utility class.
     */
    private GameLogger() {
    }

    /**
     * Obtains a logger identified by the supplied owning class.
     *
     * @param owner the class associated with the logger
     * @return the logger identified by the class name
     * @throws NullPointerException if the owning class is null
     */
    public static Logger getLogger(Class<?> owner) {

        Objects.requireNonNull(
                owner,
                "Logger owner must not be null"
        );

        return Logger.getLogger(owner.getName());
    }

    /**
     * Records an informational message.
     *
     * <p>Used for ordinary application lifecycle events
     * and successful operations.</p>
     *
     * @param logger the logger receiving the message
     * @param message the informational message
     * @throws NullPointerException if the logger is null
     */
    public static void info(
            Logger logger,
            String message) {

        logger.log(Level.INFO, message);
    }

    /**
     * Records a warning with its associated failure cause.
     *
     * <p>Used to report unexpected conditions that
     * may require attention without necessarily
     * preventing application operation.</p>
     *
     * @param logger the logger receiving the warning
     * @param message the descriptive warning message
     * @param cause the associated throwable, or null
     * @throws NullPointerException if the logger is null
     */
    public static void warning(
            Logger logger,
            String message,
            Throwable cause) {

        logger.log(
                Level.WARNING,
                message,
                cause
        );
    }

    /**
     * Records a severe error with its associated failure cause.
     *
     * <p>Retains the original throwable to support
     * diagnostic investigation and debugging.</p>
     *
     * @param logger the logger receiving the error
     * @param message the descriptive error message
     * @param cause the associated throwable, or null
     * @throws NullPointerException if the logger is null
     */
    public static void error(
            Logger logger,
            String message,
            Throwable cause) {

        logger.log(
                Level.SEVERE,
                message,
                cause
        );
    }
}