
package com.comp2042.model.powerup;

import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.util.GameResources;
import com.comp2042.util.RandomSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class NewCoinEffectsTest {

    private static final double EPSILON =
            0.000001;

    private Snake snake;

    private Obstacle obstacle;

    private TimedPowerUpContext context;

    private double effectiveSpeed;

    private final RandomSource randomSource =
            bound -> 0;

    @BeforeEach
    void setUp() {

        obstacle = new Obstacle(5, 5);

        snake = new Snake(
                5, 5, false, obstacle
        );

        effectiveSpeed = 8.0;

        context = new TimedPowerUpContext(
                () -> 8.0,
                () -> false,
                speed -> effectiveSpeed = speed,
                snake::ignoreBorders,
                () -> {}
        );
    }

    private ShieldCoin shieldCoin() {

        return new ShieldCoin(
                5,
                5,
                snake,
                obstacle,
                randomSource
        );
    }

    private SlowMotionCoin slowMotionCoin() {

        return new SlowMotionCoin(
                5,
                5,
                snake,
                obstacle,
                randomSource
        );
    }

    // Test 1 - Shield Coin definition.

    @Test
    void shieldCoinShouldHaveCorrectProperties() {

        Coin coin =
                shieldCoin();

        assertEquals(
                CoinType.SHIELD,
                coin.getType()
        );

        assertEquals(
                5,
                coin.getPoints()
        );

        assertEquals(
                GameResources.NORMAL_COIN,
                coin.getType().getImagePath()
        );
    }

    // Test 2 - Slow Motion Coin definition.

    @Test
    void slowMotionCoinShouldHaveCorrectProperties() {

        Coin coin =
                slowMotionCoin();

        assertEquals(
                CoinType.SLOW_MOTION,
                coin.getType()
        );

        assertEquals(
                5,
                coin.getPoints()
        );

        assertEquals(
                GameResources.NORMAL_COIN,
                coin.getType().getImagePath()
        );
    }

    // Test 3 - Original coin points remain unchanged.

    @Test
    void originalCoinPointsShouldBePreserved() {

        assertAll(

                () -> assertEquals(
                        5, CoinType.NORMAL.getPoints()
                ),

                () -> assertEquals(
                        15, CoinType.GOLD.getPoints()
                ),

                () -> assertEquals(
                        5, CoinType.RAINBOW.getPoints()
                ),

                () -> assertEquals(
                        5, CoinType.BLUE.getPoints()
                ),

                () -> assertEquals(
                        5, CoinType.SILVER.getPoints()
                )
        );
    }

    // Test 4 - Original image resources remain unchanged.

    @Test
    void originalCoinResourcesShouldBePreserved() {

        assertAll(

                () -> assertEquals(
                        GameResources.NORMAL_COIN,
                        CoinType.NORMAL.getImagePath()
                ),

                () -> assertEquals(
                        GameResources.GOLD_COIN,
                        CoinType.GOLD.getImagePath()
                ),

                () -> assertEquals(
                        GameResources.RAINBOW_COIN,
                        CoinType.RAINBOW.getImagePath()
                ),

                () -> assertEquals(
                        GameResources.BLUE_COIN,
                        CoinType.BLUE.getImagePath()
                ),

                () -> assertEquals(
                        GameResources.SILVER_COIN,
                        CoinType.SILVER.getImagePath()
                )
        );
    }

    // Test 5 - Shield activates through Coin.applyEffect.

    @Test
    void shieldCoinShouldActivateShield() {

        shieldCoin().applyEffect(context);

        assertTrue(
                context.isShieldActive()
        );

        assertEquals(
                Duration.ofSeconds(10),
                context.snapshot()
                        .find(PowerUpType.SHIELD)
                        .orElseThrow()
                        .remainingDuration()
        );

        assertEquals(
                8.0,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 6 - Slow Motion activates through Coin.applyEffect.

    @Test
    void slowMotionCoinShouldActivateSlowMotion() {

        slowMotionCoin().applyEffect(context);

        assertTrue(
                context.snapshot()
                        .isActive(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                context.snapshot()
                        .find(PowerUpType.SLOW_MOTION)
                        .orElseThrow()
                        .remainingDuration()
        );
    }

    // Test 7 - Collectible effects remain compatible.

    @Test
    void shieldAndSlowMotionCoinsShouldCoexist() {

        shieldCoin().applyEffect(context);

        slowMotionCoin().applyEffect(context);

        assertTrue(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot()
                        .isActive(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                2,
                context.snapshot().effects().size()
        );
    }

    // Test 8 - Preserve existing Rainbow bonus.

    @Test
    void rainbowCoinShouldRetainOriginalSpeedBonus() {

        RainbowCoin rainbowCoin =
                new RainbowCoin(
                        5,
                        5,
                        snake,
                        obstacle,
                        randomSource
                );

        rainbowCoin.applyEffect(context);

        assertEquals(
                5.0,
                rainbowCoin.getSpeedBonus(),
                EPSILON
        );

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 9 - Slow Motion replaces Rainbow.

    @Test
    void slowMotionCoinShouldReplaceRainbowEffect() {

        CoinType.RAINBOW.applyEffect(context);

        slowMotionCoin().applyEffect(context);

        assertFalse(
                context.snapshot()
                        .isActive(PowerUpType.RAINBOW)
        );

        assertTrue(
                context.snapshot()
                        .isActive(PowerUpType.SLOW_MOTION)
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 10 - Rainbow replaces Slow Motion.

    @Test
    void rainbowCoinShouldReplaceSlowMotionEffect() {

        slowMotionCoin().applyEffect(context);

        CoinType.RAINBOW.applyEffect(context);

        assertFalse(
                context.snapshot()
                        .isActive(PowerUpType.SLOW_MOTION)
        );

        assertTrue(
                context.snapshot()
                        .isActive(PowerUpType.RAINBOW)
        );

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 11 - Normal and Gold coins preserve timed effects.

    @Test
    void normalAndGoldCoinsShouldNotCancelPowerUps() {

        shieldCoin().applyEffect(context);

        slowMotionCoin().applyEffect(context);

        context.advance(
                Duration.ofSeconds(2)
        );

        PowerUpSnapshot before =
                context.snapshot();

        CoinType.NORMAL.applyEffect(context);

        CoinType.GOLD.applyEffect(context);

        assertEquals(
                before,
                context.snapshot()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );
    }

    // Test 12 - Repeated Shield Coin refreshes duration.

    @Test
    void repeatedShieldCoinShouldRefreshProtection() {

        shieldCoin().applyEffect(context);

        context.advance(
                Duration.ofSeconds(6)
        );

        shieldCoin().applyEffect(context);

        assertEquals(
                Duration.ofSeconds(10),
                context.snapshot()
                        .find(PowerUpType.SHIELD)
                        .orElseThrow()
                        .remainingDuration()
        );

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.consumeShield()
        );
    }

    // Test 13 - Repeated Slow Motion refreshes duration.

    @Test
    void repeatedSlowMotionCoinShouldNotStackReduction() {

        slowMotionCoin().applyEffect(context);

        context.advance(
                Duration.ofSeconds(5)
        );

        slowMotionCoin().applyEffect(context);

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                Duration.ofSeconds(8),
                context.snapshot()
                        .find(PowerUpType.SLOW_MOTION)
                        .orElseThrow()
                        .remainingDuration()
        );
    }

    // Test 14 - New default constructors.

    @Test
    void newCoinsShouldSupportDefaultRandomSource() {

        Coin shield =
                new ShieldCoin(
                        5, 5, snake, obstacle
                );

        Coin slowMotion =
                new SlowMotionCoin(
                        5, 5, snake, obstacle
                );

        assertEquals(
                CoinType.SHIELD,
                shield.getType()
        );

        assertEquals(
                CoinType.SLOW_MOTION,
                slowMotion.getType()
        );
    }
}
