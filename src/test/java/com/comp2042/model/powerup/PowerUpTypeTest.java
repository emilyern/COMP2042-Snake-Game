
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpTypeTest {

    // =====================================================
    // F06 - Timed power-up configuration tests
    // =====================================================

    // Test 1 - Available timed effects.

    @Test
    void shouldDefineFourTimedPowerUpTypes() {

        assertArrayEquals(

                new PowerUpType[]{
                        PowerUpType.RAINBOW,
                        PowerUpType.GHOST,
                        PowerUpType.SHIELD,
                        PowerUpType.SLOW_MOTION
                },

                PowerUpType.values()
        );
    }

    // Test 2 - Rainbow configuration.

    @Test
    void rainbowShouldHaveCorrectConfiguration() {

        PowerUpType type = PowerUpType.RAINBOW;

        assertAll(

                () -> assertEquals(
                        "Rainbow",
                        type.getDisplayName()
                ),

                () -> assertEquals(
                        Duration.ofSeconds(6),
                        type.getDuration()
                ),

                () -> assertEquals(
                        PowerUpType.EffectGroup.SPEED,
                        type.getGroup()
                )
        );
    }

    // Test 3 - Ghost configuration.

    @Test
    void ghostShouldHaveCorrectConfiguration() {

        PowerUpType type = PowerUpType.GHOST;

        assertAll(

                () -> assertEquals(
                        "Ghost",
                        type.getDisplayName()
                ),

                () -> assertEquals(
                        Duration.ofSeconds(8),
                        type.getDuration()
                ),

                () -> assertEquals(
                        PowerUpType.EffectGroup.BORDER_WRAPPING,
                        type.getGroup()
                )
        );
    }

    // Test 4 - Shield configuration.

    @Test
    void shieldShouldHaveCorrectConfiguration() {

        PowerUpType type = PowerUpType.SHIELD;

        assertAll(

                () -> assertEquals(
                        "Shield",
                        type.getDisplayName()
                ),

                () -> assertEquals(
                        Duration.ofSeconds(10),
                        type.getDuration()
                ),

                () -> assertEquals(
                        PowerUpType.EffectGroup.COLLISION_PROTECTION,
                        type.getGroup()
                )
        );
    }

    // Test 5 - Slow Motion configuration.

    @Test
    void slowMotionShouldHaveCorrectConfiguration() {

        PowerUpType type = PowerUpType.SLOW_MOTION;

        assertAll(

                () -> assertEquals(
                        "Slow Motion",
                        type.getDisplayName()
                ),

                () -> assertEquals(
                        Duration.ofSeconds(8),
                        type.getDuration()
                ),

                () -> assertEquals(
                        PowerUpType.EffectGroup.SPEED,
                        type.getGroup()
                )
        );
    }

    // Test 6 - Every timed effect has a valid duration.

    @Test
    void allPowerUpDurationsShouldBePositive() {

        for (PowerUpType type : PowerUpType.values()) {

            Duration duration = type.getDuration();

            assertNotNull(duration);

            assertFalse(
                    duration.isZero()
            );

            assertFalse(
                    duration.isNegative()
            );
        }
    }

    // Test 7 - Display names must be meaningful and unique.

    @Test
    void allPowerUpsShouldHaveUniqueDisplayNames() {

        Set<String> names = new HashSet<>();

        for (PowerUpType type : PowerUpType.values()) {

            String name = type.getDisplayName();

            assertNotNull(name);

            assertFalse(
                    name.isBlank()
            );

            assertTrue(
                    names.add(name),
                    "Duplicate power-up display name: " + name
            );
        }
    }

    // Test 8 - Every effect belongs to a group.

    @Test
    void allPowerUpsShouldHaveEffectGroups() {

        for (PowerUpType type : PowerUpType.values()) {

            assertNotNull(
                    type.getGroup()
            );
        }
    }

    // Test 9 - Three independent effect groups.

    @Test
    void shouldDefineThreeEffectGroups() {

        assertArrayEquals(

                new PowerUpType.EffectGroup[]{
                        PowerUpType.EffectGroup.SPEED,
                        PowerUpType.EffectGroup.BORDER_WRAPPING,
                        PowerUpType.EffectGroup.COLLISION_PROTECTION
                },

                PowerUpType.EffectGroup.values()
        );
    }

    // Test 10 - Slow Motion speed multiplier.

    @Test
    void slowMotionShouldReduceSpeedByThirtyFivePercent() {

        assertEquals(
                0.65,
                PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER,
                0.000001
        );

        assertEquals(
                0.35,
                1.0 - PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER,
                0.000001
        );
    }

    // Test 11 - Slow Motion speed calculations.

    @Test
    void slowMotionMultiplierShouldScaleMovementRates() {

        double multiplier =
                PowerUpType.SLOW_MOTION_SPEED_MULTIPLIER;

        assertAll(

                () -> assertEquals(
                        2.6,
                        4.0 * multiplier,
                        0.000001
                ),

                () -> assertEquals(
                        5.2,
                        8.0 * multiplier,
                        0.000001
                ),

                () -> assertEquals(
                        7.8,
                        12.0 * multiplier,
                        0.000001
                )
        );
    }

    // Test 12 - Speed effects conflict.

    @Test
    void rainbowAndSlowMotionShouldConflict() {

        assertTrue(

                PowerUpType.RAINBOW.conflictsWith(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(

                PowerUpType.SLOW_MOTION.conflictsWith(
                        PowerUpType.RAINBOW
                )
        );
    }

    // Test 13 - Compatible effects do not conflict.

    @Test
    void shieldAndGhostShouldBeCompatible() {

        assertFalse(

                PowerUpType.SHIELD.conflictsWith(
                        PowerUpType.GHOST
                )
        );

        assertFalse(

                PowerUpType.GHOST.conflictsWith(
                        PowerUpType.SHIELD
                )
        );
    }

    // Test 14 - Shield and speed effects are compatible.

    @Test
    void shieldShouldBeCompatibleWithSpeedEffects() {

        assertFalse(

                PowerUpType.SHIELD.conflictsWith(
                        PowerUpType.RAINBOW
                )
        );

        assertFalse(

                PowerUpType.SHIELD.conflictsWith(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertFalse(

                PowerUpType.RAINBOW.conflictsWith(
                        PowerUpType.SHIELD
                )
        );

        assertFalse(

                PowerUpType.SLOW_MOTION.conflictsWith(
                        PowerUpType.SHIELD
                )
        );
    }

    // Test 15 - Ghost and speed effects are compatible.

    @Test
    void ghostShouldBeCompatibleWithSpeedEffects() {

        assertFalse(

                PowerUpType.GHOST.conflictsWith(
                        PowerUpType.RAINBOW
                )
        );

        assertFalse(

                PowerUpType.GHOST.conflictsWith(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertFalse(

                PowerUpType.RAINBOW.conflictsWith(
                        PowerUpType.GHOST
                )
        );

        assertFalse(

                PowerUpType.SLOW_MOTION.conflictsWith(
                        PowerUpType.GHOST
                )
        );
    }

    // Test 16 - Repeated collection should allow refresh.

    @Test
    void powerUpShouldNotConflictWithItself() {

        for (PowerUpType type : PowerUpType.values()) {

            assertFalse(
                    type.conflictsWith(type)
            );
        }
    }

    // Test 17 - Conflict rules must be symmetrical.

    @Test
    void conflictRulesShouldBeSymmetrical() {

        for (PowerUpType first : PowerUpType.values()) {

            for (PowerUpType second : PowerUpType.values()) {

                assertEquals(

                        first.conflictsWith(second),

                        second.conflictsWith(first)
                );
            }
        }
    }

    // Test 18 - Verify every possible effect combination.

    @Test
    void conflictRulesShouldMatchEffectGroups() {

        for (PowerUpType first : PowerUpType.values()) {

            for (PowerUpType second : PowerUpType.values()) {

                boolean expectedConflict =
                        first != second
                                && first.getGroup()
                                == second.getGroup();

                assertEquals(

                        expectedConflict,

                        first.conflictsWith(second),

                        first + " and " + second
                );
            }
        }
    }

    // Test 19 - Null effect validation.

    @Test
    void shouldRejectNullPowerUpComparison() {

        for (PowerUpType type : PowerUpType.values()) {

            assertThrows(

                    NullPointerException.class,

                    () -> type.conflictsWith(null)
            );
        }
    }

    // Test 20 - Only two effects belong to the speed group.

    @Test
    void speedGroupShouldContainRainbowAndSlowMotion() {

        Set<PowerUpType> speedEffects =
                new HashSet<>(
                        Arrays.stream(PowerUpType.values())

                                .filter(type ->
                                        type.getGroup()
                                                == PowerUpType
                                                .EffectGroup.SPEED
                                )

                                .toList()
                );

        assertEquals(

                Set.of(
                        PowerUpType.RAINBOW,
                        PowerUpType.SLOW_MOTION
                ),

                speedEffects
        );
    }
}
