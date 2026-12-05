package com.comp2042.persistence;

import com.comp2042.model.Direction;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;

import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.save.SavedGame;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class SaveGameCodecTest {

    private Properties validProperties() {

        return SaveGameCodec.encode(
                SaveGameTestData.endless()
        );
    }

    private void assertInvalidProperty(
            String key,
            String value) {

        Properties properties = validProperties();

        properties.setProperty(key, value);

        assertThrows(
                IOException.class,
                () -> SaveGameCodec.decode(properties),
                "Invalid property should be rejected: "
                        + key + "=" + value
        );
    }

    // Test 1 - Adventure round trip.

    @Test
    void shouldEncodeAndDecodeAdventureGame()
            throws IOException {

        SavedGame original =
                SaveGameTestData.adventure();

        SavedGame restored =
                SaveGameCodec.decode(
                        SaveGameCodec.encode(original)
                );

        assertEquals(original, restored);

        assertEquals(
                GameMode.ADVENTURE,
                restored.mode()
        );

        assertEquals(1, restored.levelNumber());
    }

    // Test 2 - Endless round trip.

    @Test
    void shouldEncodeAndDecodeEndlessGame()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        SavedGame restored =
                SaveGameCodec.decode(
                        SaveGameCodec.encode(original)
                );

        assertEquals(original, restored);

        assertEquals(
                GameMode.ENDLESS,
                restored.mode()
        );

        assertEquals(25, restored.score());

        assertEquals(2, restored.coinsCollected());
    }

    // Test 3 - Active power-up round trip.

    @Test
    void shouldPreserveAllActivePowerUpDurations()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endlessWithPowerUps();

        SavedGame restored =
                SaveGameCodec.decode(
                        SaveGameCodec.encode(original)
                );

        assertEquals(original, restored);

        assertEquals(
                3,
                restored.snapshot().activePowerUps().size()
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.GHOST
                )
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                restored.snapshot().hasActivePowerUp(
                        PowerUpType.SHIELD
                )
        );
    }

    // Test 4 - Shield recovery.

    @Test
    void shouldPreserveShieldRecoveryDuration()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endlessWithRecovery();

        SavedGame restored =
                SaveGameCodec.decode(
                        SaveGameCodec.encode(original)
                );

        assertEquals(original, restored);

        assertEquals(
                450_000_000L,
                restored.snapshot().shieldRecoveryNanos()
        );

        assertTrue(
                restored.snapshot().isShieldRecovering()
        );
    }

    // Test 5 - Ordered snake body.

    @Test
    void shouldPreserveSnakeBodyOrder()
            throws IOException {

        SavedGame restored =
                SaveGameCodec.decode(validProperties());

        assertEquals(
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(5, 6),
                        new GridPoint(5, 7)
                ),
                restored.snapshot().snake().body()
        );

        assertEquals(
                new GridPoint(5, 5),
                restored.snapshot().snake().head()
        );

        assertEquals(
                new GridPoint(5, 7),
                restored.snapshot().snake().tail()
        );
    }

    // Test 6 - Empty collections.

    @Test
    void shouldSupportEmptyObstaclesAndPowerUps()
            throws IOException {

        SavedGame original =
                SaveGameTestData.adventure();

        Properties properties =
                SaveGameCodec.encode(original);

        assertEquals(
                "",
                properties.getProperty("obstacles")
        );

        assertEquals(
                "",
                properties.getProperty("activePowerUps")
        );

        assertEquals(
                original,
                SaveGameCodec.decode(properties)
        );
    }

    // Test 7 - F13 save format version.

    @Test
    void shouldWriteCurrentFormatVersion() {

        Properties properties = validProperties();

        assertEquals(
                "2",
                properties.getProperty("version")
        );
    }

    // Test 8 - Unsupported versions.

    @Test
    void shouldRejectUnsupportedVersions() {

        for (String version : List.of(
                "0",
                "3",
                "invalid",
                "")) {

            assertInvalidProperty(
                    "version",
                    version
            );
        }
    }

    // Test 9 - Missing required properties.

    @Test
    void shouldRejectMissingRequiredProperties() {

        Properties original = validProperties();

        for (String key : original.stringPropertyNames()) {

            Properties incomplete =
                    new Properties();

            incomplete.putAll(original);

            incomplete.remove(key);

            assertThrows(
                    IOException.class,
                    () -> SaveGameCodec.decode(incomplete),
                    "Missing property should fail: " + key
            );
        }
    }

    // Test 10 - Invalid metadata.

    @Test
    void shouldRejectInvalidSaveMetadata() {

        assertInvalidProperty(
                "sessionId",
                "not-a-valid-uuid"
        );

        assertInvalidProperty(
                "savedAt",
                "invalid-date"
        );
    }

    // Test 11 - Invalid enums.

    @Test
    void shouldRejectUnknownEnumValues() {

        assertInvalidProperty("mode", "UNKNOWN");

        assertInvalidProperty("difficulty", "EXTREME");

        assertInvalidProperty(
                "snake.direction",
                "DIAGONAL"
        );

        assertInvalidProperty(
                "snake.lastDirection",
                "UNKNOWN"
        );

        assertInvalidProperty(
                "snake.secondPendingDirection",
                "DIAGONAL"
        );

        assertInvalidProperty(
                "coin.type",
                "UNKNOWN"
        );
    }

    // Test 12 - Invalid numerical values.

    @Test
    void shouldRejectInvalidNumericValues() {

        assertInvalidProperty("score", "-1");

        assertInvalidProperty("score", "abc");

        assertInvalidProperty("coinsCollected", "-1");

        assertInvalidProperty("coinTarget", "0");

        assertInvalidProperty(
                "movementRate",
                "NaN"
        );

        assertInvalidProperty(
                "baseMovementRate",
                "Infinity"
        );

        assertInvalidProperty(
                "shieldRecoveryNanos",
                "-1"
        );
    }

    // Test 13 - Invalid boolean values.

    @Test
    void shouldRejectInvalidBooleanProperties() {

        assertInvalidProperty(
                "powerUpsEnabled",
                "yes"
        );

        assertInvalidProperty(
                "noBorder",
                "1"
        );

        assertInvalidProperty(
                "snake.keyPressed",
                "invalid"
        );
    }

    // Test 14 - Invalid coordinates.

    @Test
    void shouldRejectInvalidGridPositions() {

        assertInvalidProperty(
                "snake.body",
                "5,5;5,6;invalid"
        );

        assertInvalidProperty(
                "coin.position",
                "10"
        );

        assertInvalidProperty(
                "coin.position",
                "20,20"
        );

        assertInvalidProperty(
                "obstacles",
                "-1,5"
        );

        assertInvalidProperty(
                "snake.body",
                ""
        );
    }

    // Test 15 - Invalid occupancy.

    @Test
    void shouldRejectOverlappingAndDisconnectedPositions() {

        assertInvalidProperty(
                "snake.body",
                "5,5;5,5"
        );

        assertInvalidProperty(
                "snake.body",
                "5,5;8,8"
        );

        assertInvalidProperty(
                "coin.position",
                "5,5"
        );

        assertInvalidProperty(
                "obstacles",
                "2,2;2,2"
        );

        assertInvalidProperty(
                "obstacles",
                "5,5"
        );
    }

    // Test 16 - Invalid timed power-ups.

    @Test
    void shouldRejectInvalidPowerUpData() {

        for (String value : List.of(
                "GHOST,0",
                "SHIELD,-1",
                "UNKNOWN,1000",
                "GHOST,invalid",
                "GHOST,8000000001",
                "GHOST,1000;GHOST,2000",
                "RAINBOW,1000;SLOW_MOTION,1000")) {

            assertInvalidProperty(
                    "activePowerUps",
                    value
            );
        }
    }

    // Test 17 - Invalid shield recovery.

    @Test
    void shouldRejectExcessiveShieldRecovery() {

        assertInvalidProperty(
                "shieldRecoveryNanos",
                "750000001"
        );
    }

    // Test 18 - Completed games.

    @Test
    void shouldRejectCompletedGameSnapshots() {

        Properties properties = validProperties();

        properties.setProperty(
                "coinsCollected",
                properties.getProperty("coinTarget")
        );

        assertThrows(
                IOException.class,
                () -> SaveGameCodec.decode(properties)
        );
    }

    // Test 19 - Board size safety.

    @Test
    void shouldRejectExcessiveBoardDimensions() {

        Properties properties = validProperties();

        properties.setProperty("width", "1000");

        properties.setProperty("height", "1000");

        assertThrows(
                IOException.class,
                () -> SaveGameCodec.decode(properties)
        );
    }

    // Test 20 - Unknown future properties.

    @Test
    void shouldIgnoreUnrecognisedProperties()
            throws IOException {

        SavedGame original =
                SaveGameTestData.endless();

        Properties properties =
                SaveGameCodec.encode(original);

        properties.setProperty(
                "future.property",
                "example"
        );

        assertEquals(
                original,
                SaveGameCodec.decode(properties)
        );
    }

    // Test 21 - Null validation.

    @Test
    void shouldRejectNullInputs() {

        assertThrows(
                NullPointerException.class,
                () -> SaveGameCodec.encode(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> SaveGameCodec.decode(null)
        );
    }

    // =====================================================
    // F13 - Save-format migration and buffered movements
    // =====================================================

    // Test 22 - Legacy Version 1 compatibility.

    @Test
    void shouldDecodeLegacyVersionOneSave()
            throws IOException {

        Properties properties = validProperties();

        properties.setProperty("version", "1");

        properties.remove(
                "snake.secondPendingDirection"
        );

        SavedGame restored =
                SaveGameCodec.decode(properties);

        assertNull(
                restored.snapshot()
                        .snake()
                        .secondPendingDirection()
        );

        assertEquals(
                GameMode.ENDLESS,
                restored.mode()
        );
    }

    // Test 23 - Both buffered directions.

    @Test
    void shouldPreserveBothPendingDirections()
            throws IOException {

        Properties properties = validProperties();

        properties.setProperty(
                "snake.lastDirection",
                "UP"
        );

        properties.setProperty(
                "snake.direction",
                "LEFT"
        );

        properties.setProperty(
                "snake.keyPressed",
                "true"
        );

        properties.setProperty(
                "snake.secondPendingDirection",
                "DOWN"
        );

        SavedGame restored =
                SaveGameCodec.decode(properties);

        assertEquals(
                Direction.LEFT,
                restored.snapshot().snake().direction()
        );

        assertEquals(
                Direction.UP,
                restored.snapshot().snake().lastDirection()
        );

        assertEquals(
                Direction.DOWN,
                restored.snapshot().snake()
                        .secondPendingDirection()
        );

        assertTrue(
                restored.snapshot().snake().keyPressed()
        );

        assertEquals(
                restored,
                SaveGameCodec.decode(
                        SaveGameCodec.encode(restored)
                )
        );
    }

    // Test 24 - Invalid second direction reversal.

    @Test
    void shouldRejectReversedSecondPendingDirection() {

        Properties properties = validProperties();

        properties.setProperty(
                "snake.lastDirection",
                "UP"
        );

        properties.setProperty(
                "snake.direction",
                "LEFT"
        );

        properties.setProperty(
                "snake.keyPressed",
                "true"
        );

        properties.setProperty(
                "snake.secondPendingDirection",
                "RIGHT"
        );

        assertThrows(
                IOException.class,
                () -> SaveGameCodec.decode(properties)
        );
    }

    // Test 25 - Second input without a first input.

    @Test
    void shouldRejectSecondDirectionWithoutFirstDirection() {

        Properties properties = validProperties();

        properties.setProperty(
                "snake.keyPressed",
                "false"
        );

        properties.setProperty(
                "snake.secondPendingDirection",
                "LEFT"
        );

        assertThrows(
                IOException.class,
                () -> SaveGameCodec.decode(properties)
        );
    }
}