
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class ActivePowerUpTest {

    // Test 1 - Initial duration of every effect.

    @Test
    void shouldStartEveryEffectWithFullDuration() {

        for (PowerUpType type : PowerUpType.values()) {

            ActivePowerUp effect =
                    ActivePowerUp.start(type);

            assertEquals(
                    type,
                    effect.type()
            );

            assertEquals(
                    type.getDuration(),
                    effect.remainingDuration()
            );

            assertEquals(
                    1.0,
                    effect.remainingFraction(),
                    0.000001
            );
        }
    }

    // Test 2 - Fractional seconds.

    @Test
    void shouldCalculateRemainingSeconds() {

        ActivePowerUp effect = new ActivePowerUp(
                PowerUpType.SHIELD,
                Duration.ofMillis(7500)
        );

        assertEquals(
                7.5,
                effect.remainingSeconds(),
                0.000001
        );
    }

    // Test 3 - Remaining progress.

    @Test
    void shouldCalculateRemainingFraction() {

        ActivePowerUp effect = new ActivePowerUp(
                PowerUpType.SHIELD,
                Duration.ofSeconds(5)
        );

        assertEquals(
                0.5,
                effect.remainingFraction(),
                0.000001
        );
    }

    // Test 4 - Null effect type.

    @Test
    void shouldRejectNullPowerUpType() {

        assertThrows(
                NullPointerException.class,
                () -> ActivePowerUp.start(null)
        );

        assertThrows(
                NullPointerException.class,
                () -> new ActivePowerUp(
                        null,
                        Duration.ofSeconds(5)
                )
        );
    }

    // Test 5 - Null duration.

    @Test
    void shouldRejectNullDuration() {

        assertThrows(
                NullPointerException.class,
                () -> new ActivePowerUp(
                        PowerUpType.SHIELD,
                        null
                )
        );
    }

    // Test 6 - Zero duration.

    @Test
    void shouldRejectZeroDuration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ActivePowerUp(
                        PowerUpType.SHIELD,
                        Duration.ZERO
                )
        );
    }

    // Test 7 - Negative duration.

    @Test
    void shouldRejectNegativeDuration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new ActivePowerUp(
                        PowerUpType.SHIELD,
                        Duration.ofSeconds(-1)
                )
        );
    }

    // Test 8 - Duration exceeds configuration.

    @Test
    void shouldRejectDurationAboveConfiguredMaximum() {

        for (PowerUpType type : PowerUpType.values()) {

            assertThrows(
                    IllegalArgumentException.class,
                    () -> new ActivePowerUp(
                            type,
                            type.getDuration().plusNanos(1)
                    )
            );
        }
    }

    // Test 9 - Effect close to expiration.

    @Test
    void shouldSupportVerySmallRemainingDuration() {

        ActivePowerUp effect = new ActivePowerUp(
                PowerUpType.SHIELD,
                Duration.ofNanos(1)
        );

        assertEquals(
                Duration.ofNanos(1),
                effect.remainingDuration()
        );

        assertTrue(
                effect.remainingSeconds() > 0
        );

        assertTrue(
                effect.remainingFraction() > 0
        );

        assertTrue(
                effect.remainingFraction() < 1.0
        );
    }
}
