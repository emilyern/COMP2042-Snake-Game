package com.comp2042.util;

import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

// R16 - Centralised application logging.
public final class GameLogger {

    private GameLogger() {
    }

    public static Logger getLogger(Class<?> owner) {

        Objects.requireNonNull(
                owner,
                "Logger owner must not be null"
        );

        return Logger.getLogger(owner.getName());
    }

    public static void info(
            Logger logger,
            String message) {

        logger.log(Level.INFO, message);
    }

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