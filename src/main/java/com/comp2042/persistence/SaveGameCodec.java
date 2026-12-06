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
 * <p>Converts immutable saved gameplay snapshots into
 * Java properties and reconstructs validated saved games
 * from their persistent representation.</p>
 *
 * <p>The encoded data contains the session identifier,
 * save timestamp, game configuration, snake geometry,
 * buffered movement input, coin, obstacles, score,
 * active power-ups and Shield recovery duration.</p>
 *
 * <p>F13 - Version 2 preserves two buffered directions.
 * Legacy Version 1 saved games remain supported.
 * Version 1 saves are reconstructed without a second
 * pending direction.</p>
 *
 * <p>Snapshot validation is delegated to the gameplay
 * restoration components before encoding and after decoding.</p>
 *
 * <p>This utility does not perform file access.
 * File reading, writing and replacement are handled
 * separately by {@link FileSaveGameRepository}.</p>
 *
 * @see SavedGame
 * @see GameSnapshot
 * @see BoardStateRestorer
 * @see PowerUpStateRestorer
 */
public final class SaveGameCodec {

    /** Format version used when encoding new saved games. */
    private static final String FORMAT_VERSION = "2";

    /** Maximum supported board capacity in grid cells. */
    private static final int MAX_BOARD_CAPACITY = 10_000;

    /**
     * Prevents instantiation of this utility class.
     */
    private SaveGameCodec() {
    }

    // =====================================================
    // Encode saved game
    // =====================================================

    /**
     * Encodes a validated saved gameplay session as properties.
     *
     * <p>Validates the snapshot before constructing its
     * persistent representation.</p>
     *
     * <p>The current format stores session metadata,
     * configuration, snake state, buffered directions,
     * coin information, obstacles, scoring information
     * and timed power-up state.</p>
     *
     * <p>Optional difficulty and second pending direction
     * values are represented by empty property strings
     * when absent.</p>
     *
     * <p>Grid position collections and active power-ups
     * are encoded using delimited strings.</p>
     *
     * <p>All newly encoded saves use the current format
     * version, including sessions restored from legacy saves.</p>
     *
     * @param savedGame the saved gameplay session to encode
     * @return properties representing the validated saved game
     * @throws NullPointerException if the saved game is null
     * @throws IllegalArgumentException if snapshot validation fails
     */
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

    /**
     * Reconstructs a saved gameplay session from stored properties.
     *
     * <p>Accepts both the current Version 2 format and
     * the legacy Version 1 format. Unsupported versions
     * are rejected before reconstructing gameplay state.</p>
     *
     * <p>Session metadata and configuration are reconstructed
     * first. Board capacity is validated before decoding
     * the snake body and obstacle collections.</p>
     *
     * <p>The snake, coin, score and active power-up state
     * are reconstructed using their corresponding immutable
     * snapshot models.</p>
     *
     * <p>Legacy saves are migrated by treating the second
     * buffered direction as absent.</p>
     *
     * <p>The complete snapshot is validated before being
     * returned as a {@link SavedGame}. Invalid values,
     * inconsistent state and unsupported configurations
     * are reported as input/output failures.</p>
     *
     * <p>This operation does not modify the supplied
     * properties or their underlying saved file.</p>
     *
     * @param properties the properties containing saved gameplay
     * @return the reconstructed and validated saved game
     * @throws NullPointerException if the properties are null
     * @throws IOException if the format version is unsupported,
     *         required properties are missing or the saved
     *         gameplay data is invalid
     */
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

    /**
     * Reads the second buffered movement direction.
     *
     * <p>Version 1 saves contain at most one pending
     * direction and therefore return null without
     * requiring the second-direction property.</p>
     *
     * <p>Version 2 requires the property to exist,
     * although its value may be empty when no second
     * direction is buffered.</p>
     *
     * @param properties the properties containing snake input state
     * @param version the supported saved-game format version
     * @return the second pending direction, or null when absent
     * @throws IOException if the required property is missing
     * @throws IllegalArgumentException if the stored direction
     *         does not match a supported direction constant
     */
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

    /**
     * Validates a complete gameplay snapshot.
     *
     * <p>Checks the supported board capacity, snake body
     * geometry, gameplay configuration and timed power-up
     * state using the existing restoration components.</p>
     *
     * <p>Reusing the restoration validation rules ensures
     * that encoding and decoding apply the same gameplay
     * requirements without duplicating those algorithms.</p>
     *
     * @param snapshot the gameplay snapshot to validate
     * @throws NullPointerException if the snapshot is null
     * @throws IllegalArgumentException if the snapshot contains
     *         unsupported or inconsistent gameplay information
     */
    private static void validateSnapshot(
            GameSnapshot snapshot) {

        validateCapacity(snapshot.configuration());

        BoardStateRestorer.validateSnakeBody(snapshot);

        BoardStateRestorer.restoreConfiguration(
                snapshot.configuration()
        );

        PowerUpStateRestorer.validate(snapshot);
    }

    /**
     * Validates the configured gameplay board capacity.
     *
     * <p>The maximum supported capacity limits the size
     * of saved grid-position collections.</p>
     *
     * @param configuration the saved gameplay configuration
     * @throws IllegalArgumentException if the board capacity
     *         exceeds the supported maximum
     */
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

    /**
     * Encodes a grid position as comma-separated coordinates.
     *
     * <p>The horizontal coordinate precedes the vertical
     * coordinate, using the format {@code x,y}.</p>
     *
     * @param point the grid position to encode
     * @return the comma-separated coordinate representation
     * @throws NullPointerException if the point is null
     */
    private static String encodePoint(GridPoint point) {

        return point.x() + "," + point.y();
    }

    /**
     * Encodes an ordered collection of grid positions.
     *
     * <p>Individual positions use comma-separated coordinates,
     * while consecutive positions are separated by semicolons.</p>
     *
     * <p>For example, positions (2, 3) and (2, 4) are
     * represented by {@code 2,3;2,4}.</p>
     *
     * <p>An empty collection produces an empty string.
     * The original iteration order is preserved.</p>
     *
     * @param points the grid positions to encode
     * @return the semicolon-separated position representation
     * @throws NullPointerException if the list or a point is null
     */
    private static String encodePoints(
            List<GridPoint> points) {

        return points.stream()
                .map(SaveGameCodec::encodePoint)
                .collect(Collectors.joining(";"));
    }

    /**
     * Reconstructs a grid position from its encoded coordinates.
     *
     * <p>Exactly two comma-separated integer values
     * must be present.</p>
     *
     * <p>Board-specific position validation is performed
     * separately by the gameplay snapshot and restoration
     * components.</p>
     *
     * @param value the encoded grid position
     * @return the reconstructed grid point
     * @throws IllegalArgumentException if the value does not
     *         contain exactly two valid integer coordinates
     */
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

    /**
     * Reconstructs an ordered collection of grid positions.
     *
     * <p>An empty encoded value produces an empty list.
     * Otherwise, individual positions are separated by
     * semicolons and decoded in their original order.</p>
     *
     * <p>The number of encoded positions must not exceed
     * the supplied limit, which is normally derived from
     * the configured board capacity.</p>
     *
     * <p>The returned list is immutable. Further geometry
     * and occupancy validation is performed separately.</p>
     *
     * @param value the encoded position collection
     * @param maximumPoints the maximum permitted number of positions
     * @return an immutable list of reconstructed grid positions
     * @throws IllegalArgumentException if the collection exceeds
     *         the position limit or contains invalid coordinates
     */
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

    /**
     * Encodes the active timed power-up states.
     *
     * <p>Each effect is represented by its enum name
     * followed by its remaining duration in nanoseconds,
     * separated by a comma.</p>
     *
     * <p>Consecutive effects are separated by semicolons.
     * An empty effect collection produces an empty string.</p>
     *
     * <p>Remaining durations are preserved as integer
     * nanosecond values rather than rounded display times.</p>
     *
     * @param effects the active power-up states to encode
     * @return the encoded collection of timed effects
     */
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

    /**
     * Reconstructs active timed power-up states.
     *
     * <p>An empty encoded value produces an empty list.
     * Otherwise, individual effects are separated
     * by semicolons.</p>
     *
     * <p>The number of stored effects cannot exceed
     * the number of supported power-up types.</p>
     *
     * <p>Each entry must contain exactly two fields:
     * a valid power-up type and a remaining duration
     * expressed in nanoseconds.</p>
     *
     * <p>Further validation of effect durations and
     * compatibility is performed by the snapshot model
     * and power-up restoration components.</p>
     *
     * @param value the encoded active power-up states
     * @return an immutable list of reconstructed power-up states
     * @throws IllegalArgumentException if the effect count,
     *         entry structure, type or duration is invalid
     */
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

    /**
     * Stores a value using its string representation.
     *
     * <p>Centralises conversion of numerical values,
     * Boolean values and other supported objects into
     * the string-based Java properties format.</p>
     *
     * @param properties the destination properties
     * @param key the property name
     * @param value the value to convert and store
     */
    private static void put(
            Properties properties,
            String key,
            Object value) {

        properties.setProperty(
                key,
                String.valueOf(value)
        );
    }

    /**
     * Retrieves a required property whose value may be empty.
     *
     * <p>Missing properties are rejected. Leading and
     * trailing whitespace are removed from existing values.</p>
     *
     * <p>This method is used for properties representing
     * optional values or potentially empty collections.</p>
     *
     * @param properties the stored saved-game properties
     * @param key the required property name
     * @return the stripped property value, which may be empty
     * @throws IOException if the required property is missing
     */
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

    /**
     * Retrieves a required non-blank property.
     *
     * <p>Reuses the existing property retrieval operation
     * before rejecting blank values.</p>
     *
     * @param properties the stored saved-game properties
     * @param key the required property name
     * @return the stripped non-blank property value
     * @throws IOException if the property is missing or blank
     */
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

    /**
     * Reads a required integer property.
     *
     * @param properties the stored saved-game properties
     * @param key the integer property name
     * @return the parsed integer value
     * @throws IOException if the property is missing or blank
     * @throws NumberFormatException if the value is not
     *         a valid integer
     */
    private static int readInt(
            Properties properties,
            String key) throws IOException {

        return Integer.parseInt(
                require(properties, key)
        );
    }

    /**
     * Reads a required long integer property.
     *
     * <p>Used for stored durations that require a larger
     * integer range than ordinary gameplay scores
     * and coordinates.</p>
     *
     * @param properties the stored saved-game properties
     * @param key the long integer property name
     * @return the parsed long integer value
     * @throws IOException if the property is missing or blank
     * @throws NumberFormatException if the value is not
     *         a valid long integer
     */
    private static long readLong(
            Properties properties,
            String key) throws IOException {

        return Long.parseLong(
                require(properties, key)
        );
    }

    /**
     * Reads a required floating-point property.
     *
     * <p>Gameplay-specific range and finiteness validation
     * are performed separately by the snapshot models
     * and restoration components.</p>
     *
     * @param properties the stored saved-game properties
     * @param key the floating-point property name
     * @return the parsed double value
     * @throws IOException if the property is missing or blank
     * @throws NumberFormatException if the value cannot
     *         be parsed as a double
     */
    private static double readDouble(
            Properties properties,
            String key) throws IOException {

        return Double.parseDouble(
                require(properties, key)
        );
    }

    /**
     * Reads and validates a required Boolean property.
     *
     * <p>Only true and false are accepted, using
     * case-insensitive comparison.</p>
     *
     * <p>Unrecognised values are rejected rather than
     * silently interpreted as false.</p>
     *
     * @param properties the stored saved-game properties
     * @param key the Boolean property name
     * @return the parsed Boolean value
     * @throws IOException if the property is missing,
     *         blank or contains an unsupported Boolean value
     */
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