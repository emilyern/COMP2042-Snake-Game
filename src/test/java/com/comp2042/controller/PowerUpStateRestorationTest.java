package com.comp2042.controller;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.model.powerup.PowerUpStateRestorer;
import com.comp2042.model.powerup.TimedPowerUpContext;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;
import com.comp2042.model.save.SnakeSnapshot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpStateRestorationTest {

    private static final long SECOND =
            1_000_000_000L;

    private static final double BASE_RATE =
            5.0;

    private AtomicLong clock;

    private AtomicReference<Double> movementRate;

    private AtomicBoolean borderWrapping;

    private AtomicInteger obstacleGenerationCount;

    private TimedPowerUpContext context;

    private PowerUpLifecycle lifecycle;

    @BeforeEach
    void setUp() {

        clock = new AtomicLong();

        movementRate =
                new AtomicReference<>(BASE_RATE);

        borderWrapping =
                new AtomicBoolean(false);

        obstacleGenerationCount =
                new AtomicInteger();

        context =
                new TimedPowerUpContext(
                        () -> BASE_RATE,
                        () -> false,
                        movementRate::set,
                        borderWrapping::set,
                        obstacleGenerationCount::incrementAndGet
                );

        lifecycle =
                new PowerUpLifecycle(
                        context,
                        clock::get
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private PowerUpSaveState effect(
            PowerUpType type,
            long remainingNanos) {

        return new PowerUpSaveState(
                type,
                remainingNanos
        );
    }

    private GameSnapshot snapshot(
            List<PowerUpSaveState> effects,
            double rate,
            long recoveryNanos) {

        GameConfigurationSnapshot configuration =
                new GameConfigurationSnapshot(
                        GameMode.ENDLESS,
                        20,
                        20,
                        true,
                        false,
                        BASE_RATE,
                        Difficulty.NORMAL,
                        0
                );

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        List.of(
                                new GridPoint(5, 5),
                                new GridPoint(5, 6)
                        ),
                        Direction.UP,
                        Direction.UP,
                        false
                );

        CoinSnapshot coin =
                new CoinSnapshot(
                        new GridPoint(10, 10),
                        CoinType.NORMAL
                );

        return new GameSnapshot(
                configuration,
                snake,
                coin,
                List.of(),
                5,
                1,
                398,
                rate,
                effects,
                recoveryNanos
        );
    }

    private Map<PowerUpType, Long> activeEffects() {

        return PowerUpStateRestorer.capture(context)
                .stream()
                .collect(
                        Collectors.toMap(
                                PowerUpSaveState::type,
                                PowerUpSaveState::remainingNanos
                        )
                );
    }

    private void assertRemaining(
            PowerUpType type,
            long expectedNanos) {

        assertEquals(
                Long.valueOf(expectedNanos),
                activeEffects().get(type)
        );
    }

    private void advanceClock(long nanos) {

        clock.addAndGet(nanos);

        lifecycle.advance();
    }

    // =====================================================
    // Test 1 - Empty saved effects
    // =====================================================

    @Test
    void restoringEmptyEffectsShouldClearPreviousEffects() {

        context.enableShield();

        context.enableBorderWrapping();

        lifecycle.restorePaused(
                snapshot(
                        List.of(),
                        BASE_RATE,
                        0L
                )
        );

        assertTrue(activeEffects().isEmpty());

        assertFalse(borderWrapping.get());

        assertEquals(
                BASE_RATE,
                movementRate.get(),
                0.0001
        );
    }

    // =====================================================
    // Test 2 - Rainbow
    // =====================================================

    @Test
    void shouldRestoreRainbowRemainingDurationAndSpeed() {

        double expectedRate =
                BASE_RATE
                        + CoinType.RAINBOW_SPEED_BONUS;

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.RAINBOW,
                                        3 * SECOND
                                )
                        ),
                        expectedRate,
                        0L
                )
        );

        assertRemaining(
                PowerUpType.RAINBOW,
                3 * SECOND
        );

        assertEquals(
                expectedRate,
                movementRate.get(),
                0.0001
        );
    }

    // =====================================================
    // Test 3 - Ghost
    // =====================================================

    @Test
    void shouldRestoreGhostAndBorderWrapping() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.GHOST,
                                        4 * SECOND
                                )
                        ),
                        BASE_RATE,
                        0L
                )
        );

        assertRemaining(
                PowerUpType.GHOST,
                4 * SECOND
        );

        assertTrue(borderWrapping.get());
    }

    // =====================================================
    // Test 4 - Shield
    // =====================================================

    @Test
    void shouldRestoreShieldProtection() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.SHIELD,
                                        7 * SECOND
                                )
                        ),
                        BASE_RATE,
                        0L
                )
        );

        assertRemaining(
                PowerUpType.SHIELD,
                7 * SECOND
        );

        assertTrue(context.isShieldActive());

        assertFalse(lifecycle.isRecovering());
    }

    // =====================================================
    // Test 5 - Slow Motion
    // =====================================================

    @Test
    void shouldRestoreSlowMotionAndReducedSpeed() {

        double expectedRate =
                BASE_RATE * 0.65;

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.SLOW_MOTION,
                                        5 * SECOND
                                )
                        ),
                        expectedRate,
                        0L
                )
        );

        assertRemaining(
                PowerUpType.SLOW_MOTION,
                5 * SECOND
        );

        assertEquals(
                expectedRate,
                movementRate.get(),
                0.0001
        );
    }

    // =====================================================
    // Test 6 - Multiple compatible power-ups
    // =====================================================

    @Test
    void shouldRestoreMultipleDifferentRemainingDurations() {

        double expectedRate =
                BASE_RATE
                        + CoinType.RAINBOW_SPEED_BONUS;

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.RAINBOW,
                                        4 * SECOND
                                ),
                                effect(
                                        PowerUpType.GHOST,
                                        3 * SECOND
                                ),
                                effect(
                                        PowerUpType.SHIELD,
                                        9 * SECOND
                                )
                        ),
                        expectedRate,
                        0L
                )
        );

        assertEquals(
                3,
                activeEffects().size()
        );

        assertRemaining(
                PowerUpType.RAINBOW,
                4 * SECOND
        );

        assertRemaining(
                PowerUpType.GHOST,
                3 * SECOND
        );

        assertRemaining(
                PowerUpType.SHIELD,
                9 * SECOND
        );

        assertTrue(borderWrapping.get());

        assertTrue(context.isShieldActive());

        assertEquals(
                expectedRate,
                movementRate.get(),
                0.0001
        );

        assertEquals(
                0,
                obstacleGenerationCount.get()
        );
    }

    // =====================================================
    // Test 7 - Snapshot immutability
    // =====================================================

    @Test
    void capturedEffectsShouldNotChangeWithLiveContext() {

        context.enableShield();

        List<PowerUpSaveState> captured =
                PowerUpStateRestorer.capture(context);

        context.advance(
                Duration.ofSeconds(2)
        );

        assertEquals(
                10 * SECOND,
                captured.getFirst().remainingNanos()
        );

        assertRemaining(
                PowerUpType.SHIELD,
                8 * SECOND
        );

        assertThrows(
                UnsupportedOperationException.class,
                captured::clear
        );
    }

    // =====================================================
    // Test 8 - Duration boundaries
    // =====================================================

    @Test
    void shouldRejectDurationsAboveMaximum() {

        for (PowerUpType type : PowerUpType.values()) {

            long invalidDuration =
                    PowerUpStateRestorer
                            .maximumDurationNanos(type)
                            + 1L;

            double rate = switch (type) {

                case RAINBOW ->
                        BASE_RATE
                                + CoinType.RAINBOW_SPEED_BONUS;

                case SLOW_MOTION ->
                        BASE_RATE * 0.65;

                default -> BASE_RATE;
            };

            GameSnapshot invalid =
                    snapshot(
                            List.of(
                                    effect(
                                            type,
                                            invalidDuration
                                    )
                            ),
                            rate,
                            0L
                    );

            assertThrows(
                    IllegalArgumentException.class,
                    () -> lifecycle.restorePaused(invalid)
            );
        }
    }

    // =====================================================
    // Test 9 - Invalid recovery duration
    // =====================================================

    @Test
    void shouldRejectExcessiveShieldRecoveryDuration() {

        GameSnapshot invalid =
                snapshot(
                        List.of(),
                        BASE_RATE,
                        750_000_001L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> lifecycle.restorePaused(invalid)
        );
    }

    // =====================================================
    // Test 10 - Shield recovery consistency
    // =====================================================

    @Test
    void shouldRejectActiveShieldDuringRecovery() {

        GameSnapshot invalid =
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.SHIELD,
                                        3 * SECOND
                                )
                        ),
                        BASE_RATE,
                        500_000_000L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> lifecycle.restorePaused(invalid)
        );
    }

    // =====================================================
    // Test 11 - Movement rate validation
    // =====================================================

    @Test
    void shouldRejectInconsistentMovementRate() {

        GameSnapshot invalid =
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.SLOW_MOTION,
                                        3 * SECOND
                                )
                        ),
                        BASE_RATE,
                        0L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> lifecycle.restorePaused(invalid)
        );
    }

    // =====================================================
    // Test 12 - Preserve state after validation failure
    // =====================================================

    @Test
    void invalidRestorationShouldPreservePreviousEffects() {

        context.enableShield();

        GameSnapshot invalid =
                snapshot(
                        List.of(),
                        BASE_RATE + 100.0,
                        0L
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> lifecycle.restorePaused(invalid)
        );

        assertTrue(context.isShieldActive());

        assertRemaining(
                PowerUpType.SHIELD,
                10 * SECOND
        );
    }

    // =====================================================
    // Test 13 - Paused restoration
    // =====================================================

    @Test
    void loadedPowerUpsShouldRemainFrozenUntilResume() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.GHOST,
                                        3 * SECOND
                                )
                        ),
                        BASE_RATE,
                        0L
                )
        );

        assertFalse(lifecycle.isRunning());

        advanceClock(60 * SECOND);

        assertRemaining(
                PowerUpType.GHOST,
                3 * SECOND
        );

        assertTrue(borderWrapping.get());
    }

    // =====================================================
    // Test 14 - Resume saved countdown
    // =====================================================

    @Test
    void resumedEffectsShouldExpireAtRestoredDuration() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.GHOST,
                                        3 * SECOND
                                )
                        ),
                        BASE_RATE,
                        0L
                )
        );

        advanceClock(100 * SECOND);

        lifecycle.resume();

        advanceClock(SECOND);

        assertRemaining(
                PowerUpType.GHOST,
                2 * SECOND
        );

        advanceClock(2 * SECOND);

        assertFalse(
                activeEffects().containsKey(
                        PowerUpType.GHOST
                )
        );

        assertFalse(borderWrapping.get());
    }

    // =====================================================
    // Test 15 - Shield recovery restoration
    // =====================================================

    @Test
    void shouldRestoreRemainingShieldRecovery() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(),
                        BASE_RATE,
                        450_000_000L
                )
        );

        assertTrue(lifecycle.isRecovering());

        assertEquals(
                Duration.ofMillis(450),
                lifecycle.remainingRecovery()
        );

        advanceClock(10 * SECOND);

        assertEquals(
                Duration.ofMillis(450),
                lifecycle.remainingRecovery()
        );

        lifecycle.resume();

        advanceClock(200_000_000L);

        assertEquals(
                Duration.ofMillis(250),
                lifecycle.remainingRecovery()
        );

        advanceClock(250_000_000L);

        assertFalse(lifecycle.isRecovering());

        assertEquals(
                Duration.ZERO,
                lifecycle.remainingRecovery()
        );
    }

    // =====================================================
    // Test 16 - Running lifecycle protection
    // =====================================================

    @Test
    void shouldRejectRestorationDuringActiveGameplay() {

        lifecycle.resume();

        GameSnapshot saved =
                snapshot(
                        List.of(),
                        BASE_RATE,
                        0L
                );

        assertThrows(
                IllegalStateException.class,
                () -> lifecycle.restorePaused(saved)
        );

        assertTrue(lifecycle.isRunning());
    }

    // =====================================================
    // Test 17 - Clear restored state
    // =====================================================

    @Test
    void stoppingShouldClearRestoredEffectsAndRecovery() {

        lifecycle.restorePaused(
                snapshot(
                        List.of(
                                effect(
                                        PowerUpType.GHOST,
                                        3 * SECOND
                                )
                        ),
                        BASE_RATE,
                        400_000_000L
                )
        );

        lifecycle.stop();

        assertFalse(lifecycle.isRunning());

        assertFalse(lifecycle.isRecovering());

        assertTrue(activeEffects().isEmpty());

        assertFalse(borderWrapping.get());
    }

    // =====================================================
    // Test 18 - Null validation
    // =====================================================

    @Test
    void shouldRejectNullRestorationDependencies() {

        GameSnapshot saved =
                snapshot(
                        List.of(),
                        BASE_RATE,
                        0L
                );

        assertThrows(
                NullPointerException.class,
                () -> lifecycle.restorePaused(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> PowerUpStateRestorer
                        .capture(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> PowerUpStateRestorer
                        .restore(null, saved)
        );

        assertThrows(
                NullPointerException.class,
                () -> PowerUpStateRestorer
                        .maximumDurationNanos(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> PowerUpStateRestorer
                        .calculateMovementRate(null)
        );
    }
}