package com.comp2042.persistence;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;
import com.comp2042.model.BoardStateRestorer;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.powerup.PowerUpStateRestorer;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SnakeSnapshot;

import java.io.IOException;
import java.time.Instant;
import java.time.DateTimeException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.UUID;

import java.util.stream.Collectors;

/**
 * F11 - Encodes and decodes versioned saved game data.
 *
 * F13 - Version 2 preserves two buffered directions.
 * Legacy Version 1 saved games remain supported.
 */
public final class SaveGameCodec {

    private static final String FORMAT_VERSION = "2";

    private static final int MAX_BOARD_CAPACITY = 10_000;

    private SaveGameCodec() {
    }

    // =====================================================
    // Encode saved game
    // =====================================================

    public static Properties encode(SavedGame savedGame) {

        Objects.requireNonNull(savedGame);

        GameSnapshot snapshot = savedGame.snapshot();

        GameConfigurationSnapshot config =
                snapshot.configuration();

        validateSnapshot(snapshot);

        Properties properties = new Properties();

        // Save metadata.

        put(properties, "version", FORMAT_VERSION);
        put(properties, "sessionId", savedGame.sessionId());
        put(properties, "savedAt", savedGame.savedAt());

        // Game configuration.

        put(properties, "mode", config.mode().name());
        put(properties, "width", config.width());
        put(properties, "height", config.height());

        put(
                properties,
                "powerUpsEnabled",
                config.powerUpsEnabled()
        );

        put(properties, "noBorder", config.noBorder());

        put(
                properties,
                "baseMovementRate",
                config.baseMovementRate()
        );

        put(
                properties,
                "difficulty",
                config.difficulty() == null
                        ? ""
                        : config.difficulty().name()
        );

        put(
                properties,
                "levelNumber",
                config.levelNumber()
        );

        // Snake state.

        SnakeSnapshot snake = snapshot.snake();

        put(
                properties,
                "snake.body",
                encodePoints(snake.body())
        );

        put(
                properties,
                "snake.direction",
                snake.direction().name()
        );

        put(
                properties,
                "snake.lastDirection",
                snake.lastDirection().name()
        );

        put(
                properties,
                "snake.keyPressed",
                snake.keyPressed()
        );

        // F13 - Second buffered direction.

        put(
                properties,
                "snake.secondPendingDirection",
                snake.secondPendingDirection() == null
                        ? ""
                        : snake.secondPendingDirection().name()
        );

        // Coin state.

        put(
                properties,
                "coin.position",
                encodePoint(snapshot.coin().position())
        );

        put(
                properties,
                "coin.type",
                snapshot.coin().type().name()
        );

        // Obstacles.

        put(
                properties,
                "obstacles",
                encodePoints(snapshot.obstacles())
        );

        // Score and movement information.

        put(properties, "score", snapshot.score());

        put(
                properties,
                "coinsCollected",
                snapshot.coinsCollected()
        );

        put(
                properties,
                "coinTarget",
                snapshot.coinTarget()
        );

        put(
                properties,
                "movementRate",
                snapshot.movementRate()
        );

        // Timed power-ups.

        put(
                properties,
                "activePowerUps",
                encodePowerUps(snapshot.activePowerUps())
        );

        put(
                properties,
                "shieldRecoveryNanos",
                snapshot.shieldRecoveryNanos()
        );

        return properties;
    }

    // =====================================================
    // Decode saved game
    // =====================================================

    public static SavedGame decode(Properties properties)
            throws IOException {

        Objects.requireNonNull(properties);

        String version = require(properties, "version");

        // F13 - Accept both current and legacy saves.

        if (!FORMAT_VERSION.equals(version)
                && !"1".equals(version)) {

            throw new IOException(
                    "Unsupported save game version: "
                            + version
            );
        }

        try {

            UUID sessionId = UUID.fromString(
                    require(properties, "sessionId")
            );

            Instant savedAt = Instant.parse(
                    require(properties, "savedAt")
            );

            GameMode mode = GameMode.valueOf(
                    require(properties, "mode")
            );

            String difficultyValue =
                    requireAllowEmpty(
                            properties,
                            "difficulty"
                    );

            Difficulty difficulty =
                    difficultyValue.isEmpty()
                            ? null
                            : Difficulty.valueOf(
                            difficultyValue
                    );

            GameConfigurationSnapshot configuration =
                    new GameConfigurationSnapshot(
                            mode,
                            readInt(properties, "width"),
                            readInt(properties, "height"),
                            readBoolean(
                                    properties,
                                    "powerUpsEnabled"
                            ),
                            readBoolean(
                                    properties,
                                    "noBorder"
                            ),
                            readDouble(
                                    properties,
                                    "baseMovementRate"
                            ),
                            difficulty,
                            readInt(
                                    properties,
                                    "levelNumber"
                            )
                    );

            validateCapacity(configuration);

            SnakeSnapshot snake =
                    new SnakeSnapshot(
                            decodePoints(
                                    require(
                                            properties,
                                            "snake.body"
                                    ),
                                    configuration.boardCapacity()
                            ),
                            Direction.valueOf(
                                    require(
                                            properties,
                                            "snake.direction"
                                    )
                            ),
                            Direction.valueOf(
                                    require(
                                            properties,
                                            "snake.lastDirection"
                                    )
                            ),
                            readBoolean(
                                    properties,
                                    "snake.keyPressed"
                            ),
                            readSecondPendingDirection(
                                    properties,
                                    version
                            )
                    );

            CoinSnapshot coin =
                    new CoinSnapshot(
                            decodePoint(
                                    require(
                                            properties,
                                            "coin.position"
                                    )
                            ),
                            CoinType.valueOf(
                                    require(
                                            properties,
                                            "coin.type"
                                    )
                            )
                    );

            GameSnapshot snapshot =
                    new GameSnapshot(
                            configuration,
                            snake,
                            coin,
                            decodePoints(
                                    requireAllowEmpty(
                                            properties,
                                            "obstacles"
                                    ),
                                    configuration.boardCapacity()
                            ),
                            readInt(properties, "score"),
                            readInt(
                                    properties,
                                    "coinsCollected"
                            ),
                            readInt(
                                    properties,
                                    "coinTarget"
                            ),
                            readDouble(
                                    properties,
                                    "movementRate"
                            ),
                            decodePowerUps(
                                    requireAllowEmpty(
                                            properties,
                                            "activePowerUps"
                                    )
                            ),
                            readLong(
                                    properties,
                                    "shieldRecoveryNanos"
                            )
                    );

            validateSnapshot(snapshot);

            return new SavedGame(
                    sessionId,
                    savedAt,
                    snapshot
            );

        } catch (IllegalArgumentException
                 | IllegalStateException
                 | DateTimeException
                 | NullPointerException exception) {

            throw new IOException(
                    "Invalid saved game data",
                    exception
            );
        }
    }

    // =====================================================
    // F13 - Buffered direction migration
    // =====================================================

    private static Direction readSecondPendingDirection(
            Properties properties,
            String version) throws IOException {

        // Version 1 saves contain at most one pending turn.

        if ("1".equals(version)) {

            return null;
        }

        String value =
                requireAllowEmpty(
                        properties,
                        "snake.secondPendingDirection"
                );

        return value.isEmpty()
                ? null
                : Direction.valueOf(value);
    }

    // =====================================================
    // Complete snapshot validation
    // =====================================================

    private static void validateSnapshot(
            GameSnapshot snapshot) {

        validateCapacity(snapshot.configuration());

        BoardStateRestorer.validateSnakeBody(snapshot);

        BoardStateRestorer.restoreConfiguration(
                snapshot.configuration()
        );

        PowerUpStateRestorer.validate(snapshot);
    }

    private static void validateCapacity(
            GameConfigurationSnapshot configuration) {

        if (configuration.boardCapacity()
                > MAX_BOARD_CAPACITY) {

            throw new IllegalArgumentException(
                    "Saved board exceeds maximum supported capacity"
            );
        }
    }

    // =====================================================
    // Grid point encoding
    // =====================================================

    private static String encodePoint(GridPoint point) {

        return point.x() + "," + point.y();
    }

    private static String encodePoints(
            List<GridPoint> points) {

        return points.stream()
                .map(SaveGameCodec::encodePoint)
                .collect(Collectors.joining(";"));
    }

    private static GridPoint decodePoint(String value) {

        String[] parts = value.split(",", -1);

        if (parts.length != 2) {

            throw new IllegalArgumentException(
                    "Invalid grid point: " + value
            );
        }

        return new GridPoint(
                Integer.parseInt(parts[0]),
                Integer.parseInt(parts[1])
        );
    }

    private static List<GridPoint> decodePoints(
            String value,
            int maximumPoints) {

        if (value.isEmpty()) {

            return List.of();
        }

        String[] parts = value.split(";", -1);

        if (parts.length > maximumPoints) {

            throw new IllegalArgumentException(
                    "Too many saved grid positions"
            );
        }

        List<GridPoint> points = new ArrayList<>();

        for (String part : parts) {

            points.add(decodePoint(part));
        }

        return List.copyOf(points);
    }

    // =====================================================
    // Power-up encoding
    // =====================================================

    private static String encodePowerUps(
            List<PowerUpSaveState> effects) {

        return effects.stream()
                .map(effect ->
                        effect.type().name()
                                + ","
                                + effect.remainingNanos()
                )
                .collect(Collectors.joining(";"));
    }

    private static List<PowerUpSaveState> decodePowerUps(
            String value) {

        if (value.isEmpty()) {

            return List.of();
        }

        String[] entries = value.split(";", -1);

        if (entries.length > PowerUpType.values().length) {

            throw new IllegalArgumentException(
                    "Too many active power-ups"
            );
        }

        List<PowerUpSaveState> effects =
                new ArrayList<>();

        for (String entry : entries) {

            String[] parts = entry.split(",", -1);

            if (parts.length != 2) {

                throw new IllegalArgumentException(
                        "Invalid saved power-up"
                );
            }

            effects.add(
                    new PowerUpSaveState(
                            PowerUpType.valueOf(parts[0]),
                            Long.parseLong(parts[1])
                    )
            );
        }

        return List.copyOf(effects);
    }

    // =====================================================
    // Property helpers
    // =====================================================

    private static void put(
            Properties properties,
            String key,
            Object value) {

        properties.setProperty(
                key,
                String.valueOf(value)
        );
    }

    private static String requireAllowEmpty(
            Properties properties,
            String key) throws IOException {

        String value = properties.getProperty(key);

        if (value == null) {

            throw new IOException(
                    "Missing save property: " + key
            );
        }

        return value.strip();
    }

    private static String require(
            Properties properties,
            String key) throws IOException {

        String value =
                requireAllowEmpty(properties, key);

        if (value.isBlank()) {

            throw new IOException(
                    "Empty save property: " + key
            );
        }

        return value;
    }

    private static int readInt(
            Properties properties,
            String key) throws IOException {

        return Integer.parseInt(
                require(properties, key)
        );
    }

    private static long readLong(
            Properties properties,
            String key) throws IOException {

        return Long.parseLong(
                require(properties, key)
        );
    }

    private static double readDouble(
            Properties properties,
            String key) throws IOException {

        return Double.parseDouble(
                require(properties, key)
        );
    }

    private static boolean readBoolean(
            Properties properties,
            String key) throws IOException {

        String value = require(properties, key);

        if ("true".equalsIgnoreCase(value)) {

            return true;
        }

        if ("false".equalsIgnoreCase(value)) {

            return false;
        }

        throw new IOException(
                "Invalid boolean property: " + key
        );
    }
}