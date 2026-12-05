
package com.comp2042.model.save;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GameSnapshotTest {

    private static final Direction DIRECTION =
            Direction.values()[0];

    private static final Direction LAST_DIRECTION =
            Direction.values()[1];

    private static final Instant SAVE_TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    // =====================================================
    // Test helpers
    // =====================================================

    private GameConfigurationSnapshot adventureConfig() {

        return new GameConfigurationSnapshot(
                GameMode.ADVENTURE,
                20,
                20,
                true,
                false,
                5.0,
                null,
                1
        );
    }

    private GameConfigurationSnapshot endlessConfig() {

        return new GameConfigurationSnapshot(
                GameMode.ENDLESS,
                20,
                20,
                true,
                false,
                8.0,
                Difficulty.NORMAL,
                0
        );
    }

    private GameConfigurationSnapshot disabledPowerUpConfig() {

        return new GameConfigurationSnapshot(
                GameMode.ENDLESS,
                20,
                20,
                false,
                false,
                8.0,
                Difficulty.NORMAL,
                0
        );
    }

    private SnakeSnapshot validSnake() {

        return new SnakeSnapshot(
                List.of(
                        new GridPoint(5, 5),
                        new GridPoint(5, 6),
                        new GridPoint(5, 7)
                ),
                DIRECTION,
                LAST_DIRECTION,
                false
        );
    }

    private CoinSnapshot validCoin() {

        return new CoinSnapshot(
                new GridPoint(10, 10),
                CoinType.NORMAL
        );
    }

    private List<GridPoint> validObstacles() {

        return List.of(
                new GridPoint(2, 2),
                new GridPoint(3, 2)
        );
    }

    private GameSnapshot validSnapshot() {

        return new GameSnapshot(
                adventureConfig(),
                validSnake(),
                validCoin(),
                validObstacles(),
                25,
                2,
                10,
                5.0,
                List.of(),
                0L
        );
    }

    private GameSnapshot snapshotWithBoard(
            SnakeSnapshot snake,
            CoinSnapshot coin,
            List<GridPoint> obstacles) {

        return new GameSnapshot(
                adventureConfig(),
                snake,
                coin,
                obstacles,
                25,
                2,
                10,
                5.0,
                List.of(),
                0L
        );
    }

    private GameSnapshot snapshotWithScore(
            int score,
            int coinsCollected,
            int coinTarget) {

        return new GameSnapshot(
                adventureConfig(),
                validSnake(),
                validCoin(),
                validObstacles(),
                score,
                coinsCollected,
                coinTarget,
                5.0,
                List.of(),
                0L
        );
    }

    private GameSnapshot snapshotWithPowerUps(
            GameConfigurationSnapshot configuration,
            CoinSnapshot coin,
            List<PowerUpSaveState> powerUps,
            long recoveryNanos) {

        return new GameSnapshot(
                configuration,
                validSnake(),
                coin,
                validObstacles(),
                25,
                2,
                10,
                5.0,
                powerUps,
                recoveryNanos
        );
    }

    // =====================================================
    // GameConfigurationSnapshot
    // =====================================================

    // Test 1

    @Test
    void shouldCaptureAdventureConfiguration() {

        GameConfigurationSnapshot config =
                adventureConfig();

        assertEquals(GameMode.ADVENTURE, config.mode());

        assertEquals(20, config.width());

        assertEquals(20, config.height());

        assertEquals(400, config.boardCapacity());

        assertEquals(1, config.levelNumber());

        assertEquals(5.0, config.baseMovementRate());

        assertTrue(config.powerUpsEnabled());

        assertFalse(config.noBorder());

        assertTrue(config.isAdventure());

        assertFalse(config.isEndless());
    }

    // Test 2

    @Test
    void shouldCaptureEndlessConfiguration() {

        GameConfigurationSnapshot config =
                endlessConfig();

        assertEquals(GameMode.ENDLESS, config.mode());

        assertEquals(Difficulty.NORMAL, config.difficulty());

        assertEquals(0, config.levelNumber());

        assertEquals(8.0, config.baseMovementRate());

        assertTrue(config.isEndless());

        assertFalse(config.isAdventure());
    }

    // Test 3

    @Test
    void configurationShouldRejectNullMode() {

        assertThrows(
                NullPointerException.class,
                () -> new GameConfigurationSnapshot(
                        null,
                        20,
                        20,
                        true,
                        false,
                        5.0,
                        Difficulty.NORMAL,
                        0
                )
        );
    }

    // Test 4

    @Test
    void configurationShouldRejectInvalidDimensions() {

        int[][] invalidDimensions = {

                {0, 20},

                {20, 0},

                {-1, 20},

                {20, -1},

                {Integer.MAX_VALUE, 2}
        };

        for (int[] dimensions : invalidDimensions) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameConfigurationSnapshot(
                            GameMode.ENDLESS,
                            dimensions[0],
                            dimensions[1],
                            true,
                            false,
                            5.0,
                            Difficulty.NORMAL,
                            0
                    )
            );
        }
    }

    // Test 5

    @Test
    void configurationShouldRejectInvalidBaseMovementRates() {

        double[] invalidRates = {

                0.0,

                -1.0,

                Double.NaN,

                Double.POSITIVE_INFINITY,

                Double.NEGATIVE_INFINITY
        };

        for (double rate : invalidRates) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameConfigurationSnapshot(
                            GameMode.ENDLESS,
                            20,
                            20,
                            true,
                            false,
                            rate,
                            Difficulty.NORMAL,
                            0
                    )
            );
        }
    }

    // Test 6

    @Test
    void adventureConfigurationShouldRequirePositiveLevel() {

        for (int level : List.of(0, -1)) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameConfigurationSnapshot(
                            GameMode.ADVENTURE,
                            20,
                            20,
                            true,
                            false,
                            5.0,
                            null,
                            level
                    )
            );
        }
    }

    // Test 7

    @Test
    void endlessConfigurationShouldRequireDifficulty() {

        assertThrows(
                NullPointerException.class,
                () -> new GameConfigurationSnapshot(
                        GameMode.ENDLESS,
                        20,
                        20,
                        true,
                        false,
                        5.0,
                        null,
                        0
                )
        );
    }

    // Test 8

    @Test
    void endlessConfigurationShouldRejectLevelNumbers() {

        for (int level : List.of(-1, 1, 5)) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameConfigurationSnapshot(
                            GameMode.ENDLESS,
                            20,
                            20,
                            true,
                            false,
                            5.0,
                            Difficulty.NORMAL,
                            level
                    )
            );
        }
    }

    // =====================================================
    // SnakeSnapshot
    // =====================================================

    // Test 9

    @Test
    void snakeSnapshotShouldPreserveBodyOrderAndDirection() {

        SnakeSnapshot snake =
                validSnake();

        assertEquals(
                new GridPoint(5, 5),
                snake.head()
        );

        assertEquals(
                new GridPoint(5, 7),
                snake.tail()
        );

        assertEquals(3, snake.length());

        assertEquals(DIRECTION, snake.direction());

        assertEquals(
                LAST_DIRECTION,
                snake.lastDirection()
        );

        assertFalse(snake.keyPressed());
    }

    // Test 10

    @Test
    void snakeSnapshotShouldPreservePendingInput() {

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        validSnake().body(),
                        DIRECTION,
                        LAST_DIRECTION,
                        true
                );

        assertTrue(snake.keyPressed());

        assertEquals(DIRECTION, snake.direction());

        assertEquals(
                LAST_DIRECTION,
                snake.lastDirection()
        );
    }

    // Test 11

    @Test
    void snakeSnapshotShouldMakeDefensiveCopy() {

        List<GridPoint> original =
                new ArrayList<>(validSnake().body());

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        original,
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                );

        original.clear();

        assertEquals(3, snake.length());

        assertThrows(
                UnsupportedOperationException.class,
                () -> snake.body().clear()
        );
    }

    // Test 12

    @Test
    void snakeSnapshotShouldRejectEmptyBody() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new SnakeSnapshot(
                        List.of(),
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                )
        );
    }

    // Test 13

    @Test
    void snakeSnapshotShouldRejectDuplicatePositions() {

        GridPoint position =
                new GridPoint(5, 5);

        assertThrows(
                IllegalArgumentException.class,
                () -> new SnakeSnapshot(
                        List.of(position, position),
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                )
        );
    }

    // Test 14

    @Test
    void snakeSnapshotShouldRejectNullValues() {

        assertThrows(
                NullPointerException.class,
                () -> new SnakeSnapshot(
                        null,
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SnakeSnapshot(
                        validSnake().body(),
                        null,
                        LAST_DIRECTION,
                        false
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SnakeSnapshot(
                        validSnake().body(),
                        DIRECTION,
                        null,
                        false
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SnakeSnapshot(
                        Collections.singletonList(null),
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                )
        );
    }

    // =====================================================
    // CoinSnapshot
    // =====================================================

    // Test 15

    @Test
    void coinSnapshotShouldPreserveEveryCoinType() {

        GridPoint position =
                new GridPoint(10, 10);

        for (CoinType type : CoinType.values()) {

            CoinSnapshot coin =
                    new CoinSnapshot(position, type);

            assertEquals(position, coin.position());

            assertEquals(type, coin.type());
        }
    }

    // Test 16

    @Test
    void coinSnapshotShouldRejectNullValues() {

        assertThrows(
                NullPointerException.class,
                () -> new CoinSnapshot(
                        null,
                        CoinType.NORMAL
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new CoinSnapshot(
                        new GridPoint(10, 10),
                        null
                )
        );
    }

    // =====================================================
    // PowerUpSaveState
    // =====================================================

    // Test 17

    @Test
    void powerUpSnapshotShouldPreserveRemainingDuration() {

        for (PowerUpType type : PowerUpType.values()) {

            PowerUpSaveState powerUp =
                    new PowerUpSaveState(
                            type,
                            2_500_000_000L
                    );

            assertEquals(type, powerUp.type());

            assertEquals(
                    2_500_000_000L,
                    powerUp.remainingNanos()
            );

            assertEquals(
                    2.5,
                    powerUp.remainingSeconds(),
                    0.0001
            );
        }
    }

    // Test 18

    @Test
    void powerUpSnapshotShouldRejectInvalidDuration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PowerUpSaveState(
                        PowerUpType.GHOST,
                        0L
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PowerUpSaveState(
                        PowerUpType.GHOST,
                        -1L
                )
        );
    }

    // Test 19

    @Test
    void powerUpSnapshotShouldRejectNullType() {

        assertThrows(
                NullPointerException.class,
                () -> new PowerUpSaveState(
                        null,
                        1_000_000_000L
                )
        );
    }

    // =====================================================
    // GameSnapshot - valid state
    // =====================================================

    // Test 20

    @Test
    void shouldCaptureCompleteGameplaySnapshot() {

        GameSnapshot snapshot =
                validSnapshot();

        assertEquals(
                adventureConfig(),
                snapshot.configuration()
        );

        assertEquals(validSnake(), snapshot.snake());

        assertEquals(validCoin(), snapshot.coin());

        assertEquals(
                validObstacles(),
                snapshot.obstacles()
        );

        assertEquals(25, snapshot.score());

        assertEquals(2, snapshot.coinsCollected());

        assertEquals(10, snapshot.coinTarget());

        assertEquals(5.0, snapshot.movementRate());

        assertTrue(snapshot.activePowerUps().isEmpty());

        assertEquals(0L, snapshot.shieldRecoveryNanos());
    }

    // Test 21

    @Test
    void shouldCalculateDerivedGameplayInformation() {

        GameSnapshot snapshot =
                validSnapshot();

        assertEquals(8, snapshot.remainingCoins());

        assertEquals(
                0.2,
                snapshot.objectiveProgress(),
                0.0001
        );

        assertEquals(3, snapshot.snakeLength());

        assertFalse(snapshot.isShieldRecovering());

        assertFalse(snapshot.isBorderWrappingEnabled());
    }

    // Test 22

    @Test
    void shouldSupportEmptyObstacleAndPowerUpCollections() {

        GameSnapshot snapshot =
                new GameSnapshot(
                        adventureConfig(),
                        validSnake(),
                        validCoin(),
                        List.of(),
                        0,
                        0,
                        10,
                        5.0,
                        List.of(),
                        0L
                );

        assertTrue(snapshot.obstacles().isEmpty());

        assertTrue(snapshot.activePowerUps().isEmpty());

        assertEquals(0, snapshot.score());

        assertEquals(0.0, snapshot.objectiveProgress());
    }

    // Test 23

    @Test
    void snapshotCollectionsShouldBeImmutable() {

        List<GridPoint> obstacles =
                new ArrayList<>(validObstacles());

        List<PowerUpSaveState> powerUps =
                new ArrayList<>(
                        List.of(
                                new PowerUpSaveState(
                                        PowerUpType.GHOST,
                                        3_000_000_000L
                                )
                        )
                );

        GameSnapshot snapshot =
                new GameSnapshot(
                        adventureConfig(),
                        validSnake(),
                        validCoin(),
                        obstacles,
                        25,
                        2,
                        10,
                        5.0,
                        powerUps,
                        0L
                );

        obstacles.clear();

        powerUps.clear();

        assertEquals(2, snapshot.obstacles().size());

        assertEquals(1, snapshot.activePowerUps().size());

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.obstacles().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> snapshot.activePowerUps().clear()
        );
    }

    // =====================================================
    // GameSnapshot - score validation
    // =====================================================

    // Test 24

    @Test
    void shouldRejectNegativeScoreAndCoinCount() {

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(-1, 2, 10)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(25, -1, 10)
        );
    }

    // Test 25

    @Test
    void shouldRejectInvalidTargetsAndCompletedGames() {

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(0, 0, 0)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(0, 0, -1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(50, 10, 10)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithScore(60, 11, 10)
        );
    }

    // Test 26

    @Test
    void shouldRejectInvalidCurrentMovementRate() {

        for (double rate : new double[]{
                0.0,
                -1.0,
                Double.NaN,
                Double.POSITIVE_INFINITY,
                Double.NEGATIVE_INFINITY}) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new GameSnapshot(
                            adventureConfig(),
                            validSnake(),
                            validCoin(),
                            validObstacles(),
                            25,
                            2,
                            10,
                            rate,
                            List.of(),
                            0L
                    )
            );
        }
    }

    // =====================================================
    // GameSnapshot - board validation
    // =====================================================

    // Test 27

    @Test
    void shouldRejectOutOfBoundsPositions() {

        List<GridPoint> invalidPositions =
                List.of(
                        new GridPoint(-1, 5),
                        new GridPoint(5, -1),
                        new GridPoint(20, 5),
                        new GridPoint(5, 20)
                );

        for (GridPoint position : invalidPositions) {

            SnakeSnapshot invalidSnake =
                    new SnakeSnapshot(
                            List.of(position),
                            DIRECTION,
                            LAST_DIRECTION,
                            false
                    );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> snapshotWithBoard(
                            invalidSnake,
                            validCoin(),
                            validObstacles()
                    )
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> snapshotWithBoard(
                            validSnake(),
                            new CoinSnapshot(
                                    position,
                                    CoinType.NORMAL
                            ),
                            validObstacles()
                    )
            );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> snapshotWithBoard(
                            validSnake(),
                            validCoin(),
                            List.of(position)
                    )
            );
        }
    }

    // Test 28

    @Test
    void shouldRejectOverlappingObstacles() {

        GridPoint obstacle =
                new GridPoint(2, 2);

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        validCoin(),
                        List.of(obstacle, obstacle)
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        validCoin(),
                        List.of(validSnake().head())
                )
        );
    }

    // Test 29

    @Test
    void shouldRejectCoinOverlappingSnakeOrObstacle() {

        CoinSnapshot overlappingSnake =
                new CoinSnapshot(
                        validSnake().head(),
                        CoinType.NORMAL
                );

        CoinSnapshot overlappingObstacle =
                new CoinSnapshot(
                        validObstacles().getFirst(),
                        CoinType.NORMAL
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        overlappingSnake,
                        validObstacles()
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        overlappingObstacle,
                        validObstacles()
                )
        );
    }

    // Test 30

    @Test
    void shouldAcceptValidBoardBoundaryPositions() {

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        List.of(new GridPoint(0, 0)),
                        DIRECTION,
                        LAST_DIRECTION,
                        false
                );

        CoinSnapshot coin =
                new CoinSnapshot(
                        new GridPoint(19, 19),
                        CoinType.NORMAL
                );

        GameSnapshot snapshot =
                snapshotWithBoard(
                        snake,
                        coin,
                        List.of(
                                new GridPoint(0, 19),
                                new GridPoint(19, 0)
                        )
                );

        assertEquals(1, snapshot.snakeLength());

        assertEquals(2, snapshot.obstacles().size());

        assertEquals(
                new GridPoint(19, 19),
                snapshot.coin().position()
        );
    }

    // =====================================================
    // GameSnapshot - power-up validation
    // =====================================================

    // Test 31

    @Test
    void shouldPreserveCompatibleActivePowerUps() {

        List<PowerUpSaveState> powerUps =
                List.of(
                        new PowerUpSaveState(
                                PowerUpType.RAINBOW,
                                4_000_000_000L
                        ),
                        new PowerUpSaveState(
                                PowerUpType.GHOST,
                                5_000_000_000L
                        ),
                        new PowerUpSaveState(
                                PowerUpType.SHIELD,
                                6_000_000_000L
                        )
                );

        GameSnapshot snapshot =
                snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        powerUps,
                        0L
                );

        assertEquals(powerUps, snapshot.activePowerUps());

        assertTrue(
                snapshot.hasActivePowerUp(PowerUpType.RAINBOW)
        );

        assertTrue(
                snapshot.hasActivePowerUp(PowerUpType.GHOST)
        );

        assertTrue(
                snapshot.hasActivePowerUp(PowerUpType.SHIELD)
        );

        assertFalse(
                snapshot.hasActivePowerUp(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(snapshot.isBorderWrappingEnabled());
    }

    // Test 32

    @Test
    void shouldRejectConflictingAndDuplicatePowerUps() {

        PowerUpSaveState rainbow =
                new PowerUpSaveState(
                        PowerUpType.RAINBOW,
                        3_000_000_000L
                );

        PowerUpSaveState slowMotion =
                new PowerUpSaveState(
                        PowerUpType.SLOW_MOTION,
                        4_000_000_000L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        List.of(rainbow, slowMotion),
                        0L
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        List.of(rainbow, rainbow),
                        0L
                )
        );
    }

    // Test 33

    @Test
    void shouldRejectPowerUpStateWhenDisabled() {

        GameConfigurationSnapshot config =
                disabledPowerUpConfig();

        PowerUpSaveState ghost =
                new PowerUpSaveState(
                        PowerUpType.GHOST,
                        3_000_000_000L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        config,
                        validCoin(),
                        List.of(ghost),
                        0L
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        config,
                        new CoinSnapshot(
                                new GridPoint(10, 10),
                                CoinType.SHIELD
                        ),
                        List.of(),
                        0L
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        config,
                        validCoin(),
                        List.of(),
                        500_000_000L
                )
        );

        GameSnapshot valid =
                snapshotWithPowerUps(
                        config,
                        validCoin(),
                        List.of(),
                        0L
                );

        assertTrue(valid.activePowerUps().isEmpty());
    }

    // Test 34

    @Test
    void shouldPreserveShieldRecoveryDuration() {

        GameSnapshot snapshot =
                snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        List.of(),
                        450_000_000L
                );

        assertTrue(snapshot.isShieldRecovering());

        assertEquals(
                450_000_000L,
                snapshot.shieldRecoveryNanos()
        );

        assertFalse(
                snapshot.hasActivePowerUp(PowerUpType.SHIELD)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        List.of(),
                        -1L
                )
        );
    }

    // Test 35

    @Test
    void shouldPreservePermanentBorderWrapping() {

        GameConfigurationSnapshot config =
                new GameConfigurationSnapshot(
                        GameMode.ENDLESS,
                        20,
                        20,
                        true,
                        true,
                        5.0,
                        Difficulty.NORMAL,
                        0
                );

        GameSnapshot snapshot =
                snapshotWithPowerUps(
                        config,
                        validCoin(),
                        List.of(),
                        0L
                );

        assertTrue(snapshot.isBorderWrappingEnabled());

        assertFalse(
                snapshot.hasActivePowerUp(PowerUpType.GHOST)
        );
    }

    // =====================================================
    // GameSnapshot - null validation
    // =====================================================

    // Test 36

    @Test
    void shouldRejectNullSnapshotComponents() {

        assertThrows(
                NullPointerException.class,
                () -> new GameSnapshot(
                        null,
                        validSnake(),
                        validCoin(),
                        validObstacles(),
                        25,
                        2,
                        10,
                        5.0,
                        List.of(),
                        0L
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithBoard(
                        null,
                        validCoin(),
                        validObstacles()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        null,
                        validObstacles()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        validCoin(),
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        null,
                        0L
                )
        );
    }

    // Test 37

    @Test
    void shouldRejectNullCollectionElements() {

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithBoard(
                        validSnake(),
                        validCoin(),
                        Collections.singletonList(null)
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> snapshotWithPowerUps(
                        adventureConfig(),
                        validCoin(),
                        Collections.singletonList(null),
                        0L
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> validSnapshot().hasActivePowerUp(null)
        );
    }

    // =====================================================
    // SavedGame metadata
    // =====================================================

    // Test 38

    @Test
    void savedGameShouldPreserveMetadata() {

        UUID sessionId =
                UUID.randomUUID();

        GameSnapshot snapshot =
                validSnapshot();

        SavedGame savedGame =
                new SavedGame(
                        sessionId,
                        SAVE_TIME,
                        snapshot
                );

        assertEquals(sessionId, savedGame.sessionId());

        assertEquals(SAVE_TIME, savedGame.savedAt());

        assertEquals(snapshot, savedGame.snapshot());

        assertEquals(GameMode.ADVENTURE, savedGame.mode());

        assertEquals(25, savedGame.score());

        assertEquals(2, savedGame.coinsCollected());

        assertEquals(1, savedGame.levelNumber());

        assertTrue(savedGame.difficulty().isEmpty());
    }

    // Test 39

    @Test
    void savedEndlessGameShouldPreserveDifficulty() {

        GameSnapshot snapshot =
                new GameSnapshot(
                        endlessConfig(),
                        validSnake(),
                        validCoin(),
                        validObstacles(),
                        25,
                        2,
                        398,
                        8.0,
                        List.of(),
                        0L
                );

        SavedGame savedGame =
                new SavedGame(
                        UUID.randomUUID(),
                        SAVE_TIME,
                        snapshot
                );

        assertEquals(GameMode.ENDLESS, savedGame.mode());

        assertEquals(
                Difficulty.NORMAL,
                savedGame.difficulty().orElseThrow()
        );

        assertEquals(0, savedGame.levelNumber());
    }

    // Test 40

    @Test
    void savedGameShouldRejectNullMetadata() {

        UUID sessionId =
                UUID.randomUUID();

        assertThrows(
                NullPointerException.class,
                () -> new SavedGame(
                        null,
                        SAVE_TIME,
                        validSnapshot()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SavedGame(
                        sessionId,
                        null,
                        validSnapshot()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new SavedGame(
                        sessionId,
                        SAVE_TIME,
                        null
                )
        );
    }

    // Test 41

    @Test
    void updatingSaveShouldPreserveSessionIdentity() {

        UUID sessionId =
                UUID.randomUUID();

        SavedGame original =
                new SavedGame(
                        sessionId,
                        SAVE_TIME,
                        validSnapshot()
                );

        GameSnapshot updatedSnapshot =
                snapshotWithScore(45, 4, 10);

        Instant updatedTime =
                SAVE_TIME.plusSeconds(60);

        SavedGame updated =
                original.withSnapshot(
                        updatedSnapshot,
                        updatedTime
                );

        assertEquals(
                original.sessionId(),
                updated.sessionId()
        );

        assertEquals(updatedTime, updated.savedAt());

        assertEquals(updatedSnapshot, updated.snapshot());

        assertEquals(45, updated.score());

        assertEquals(25, original.score());

        assertEquals(SAVE_TIME, original.savedAt());
    }

    // Test 42

    @Test
    void updatingSaveShouldRejectConfigurationChanges() {

        SavedGame original =
                new SavedGame(
                        UUID.randomUUID(),
                        SAVE_TIME,
                        validSnapshot()
                );

        GameSnapshot differentConfiguration =
                new GameSnapshot(
                        endlessConfig(),
                        validSnake(),
                        validCoin(),
                        validObstacles(),
                        25,
                        2,
                        398,
                        8.0,
                        List.of(),
                        0L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> original.withSnapshot(
                        differentConfiguration,
                        SAVE_TIME.plusSeconds(60)
                )
        );
    }

    // Test 43

    @Test
    void updatingSaveShouldRejectEarlierSaveTime() {

        SavedGame original =
                new SavedGame(
                        UUID.randomUUID(),
                        SAVE_TIME,
                        validSnapshot()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> original.withSnapshot(
                        validSnapshot(),
                        SAVE_TIME.minusSeconds(1)
                )
        );
    }

    // Test 44

    @Test
    void updatingSaveShouldRejectNullValues() {

        SavedGame original =
                new SavedGame(
                        UUID.randomUUID(),
                        SAVE_TIME,
                        validSnapshot()
                );

        assertThrows(
                NullPointerException.class,
                () -> original.withSnapshot(
                        null,
                        SAVE_TIME
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> original.withSnapshot(
                        validSnapshot(),
                        null
                )
        );
    }

    // Test 45

    @Test
    void equivalentSnapshotsShouldHaveValueEquality() {

        GameSnapshot first =
                validSnapshot();

        GameSnapshot second =
                validSnapshot();

        assertEquals(first, second);

        assertEquals(
                first.hashCode(),
                second.hashCode()
        );

        UUID sessionId =
                UUID.randomUUID();

        SavedGame firstSave =
                new SavedGame(
                        sessionId,
                        SAVE_TIME,
                        first
                );

        SavedGame secondSave =
                new SavedGame(
                        sessionId,
                        SAVE_TIME,
                        second
                );

        assertEquals(firstSave, secondSave);

        assertEquals(
                firstSave.hashCode(),
                secondSave.hashCode()
        );

        assertNotEquals(
                first,
                snapshotWithScore(40, 3, 10)
        );
    }
}
