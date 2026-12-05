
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

    private static final double BASE_SPEED =
            8.0;

    private static final int WIDTH = 5;

    private static final int HEIGHT = 5;

    private Obstacle obstacle;

    private Snake snake;

    private TimedPowerUpContext context;

    private double effectiveSpeed;

    private boolean effectiveWrapping;

    private final RandomSource randomSource =
            bound -> 0;

    @BeforeEach
    void setUp() {

        obstacle = new Obstacle(
                WIDTH,
                HEIGHT
        );

        snake = new Snake(
                WIDTH,
                HEIGHT,
                false,
                obstacle
        );

        effectiveSpeed =
                BASE_SPEED;

        effectiveWrapping = false;

        context = new TimedPowerUpContext(
                () -> BASE_SPEED,
                () -> false,
                speed -> effectiveSpeed = speed,
                wrapping -> effectiveWrapping = wrapping,
                () -> {}
        );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private ShieldCoin createShieldCoin() {

        return new ShieldCoin(
                WIDTH,
                HEIGHT,
                snake,
                obstacle,
                randomSource
        );
    }

    private SlowMotionCoin createSlowMotionCoin() {

        return new SlowMotionCoin(
                WIDTH,
                HEIGHT,
                snake,
                obstacle,
                randomSource
        );
    }

    private RainbowCoin createRainbowCoin() {

        return new RainbowCoin(
                WIDTH,
                HEIGHT,
                snake,
                obstacle,
                randomSource
        );
    }

    private Duration remaining(
            PowerUpType type) {

        return context.snapshot()
                .find(type)
                .orElseThrow()
                .remainingDuration();
    }

    // =====================================================
    // Coin properties
    // =====================================================

    // Test 1

    @Test
    void shieldCoinShouldHaveCorrectProperties() {

        ShieldCoin shield =
                createShieldCoin();

        assertEquals(
                CoinType.SHIELD,
                shield.getType()
        );

        assertEquals(
                5,
                shield.getPoints()
        );

        assertEquals(
                GameResources.SHIELD_COIN,
                shield.getType().getImagePath()
        );

        assertNotEquals(
                GameResources.NORMAL_COIN,
                shield.getType().getImagePath()
        );

        assertNotEquals(
                GameResources.SLOW_MOTION_COIN,
                shield.getType().getImagePath()
        );
    }

    // Test 2

    @Test
    void slowMotionCoinShouldHaveCorrectProperties() {

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        assertEquals(
                CoinType.SLOW_MOTION,
                slowMotion.getType()
        );

        assertEquals(
                5,
                slowMotion.getPoints()
        );

        assertEquals(
                GameResources.SLOW_MOTION_COIN,
                slowMotion.getType().getImagePath()
        );

        assertNotEquals(
                GameResources.NORMAL_COIN,
                slowMotion.getType().getImagePath()
        );

        assertNotEquals(
                GameResources.SHIELD_COIN,
                slowMotion.getType().getImagePath()
        );
    }

    // Test 3

    @Test
    void originalCoinPropertiesShouldRemainUnchanged() {

        assertAll(

                () -> assertEquals(
                        5,
                        CoinType.NORMAL.getPoints()
                ),

                () -> assertEquals(
                        15,
                        CoinType.GOLD.getPoints()
                ),

                () -> assertEquals(
                        5,
                        CoinType.RAINBOW.getPoints()
                ),

                () -> assertEquals(
                        5,
                        CoinType.BLUE.getPoints()
                ),

                () -> assertEquals(
                        5,
                        CoinType.SILVER.getPoints()
                ),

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

    // =====================================================
    // Shield effect
    // =====================================================

    // Test 4

    @Test
    void shieldCoinShouldActivateShieldEffect() {

        ShieldCoin shield =
                createShieldCoin();

        shield.applyEffect(context);

        assertTrue(
                context.isShieldActive()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SHIELD
                )
        );

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                BASE_SPEED,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                effectiveWrapping
        );
    }

    // =====================================================
    // Slow Motion effect
    // =====================================================

    // Test 5

    @Test
    void slowMotionCoinShouldReduceMovementSpeed() {

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        slowMotion.applyEffect(context);

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                BASE_SPEED * 0.65,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertFalse(
                context.isShieldActive()
        );
    }

    // =====================================================
    // Compatible power-up effects
    // =====================================================

    // Test 6

    @Test
    void shieldAndSlowMotionShouldCoexistWithGhost() {

        ShieldCoin shield =
                createShieldCoin();

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        context.enableBorderWrapping();

        shield.applyEffect(context);

        slowMotion.applyEffect(context);

        assertEquals(
                3,
                context.snapshot().effects().size()
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SHIELD
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.GHOST
                )
        );

        assertTrue(
                effectiveWrapping
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );
    }

    // =====================================================
    // Rainbow effect
    // =====================================================

    // Test 7

    @Test
    void rainbowCoinShouldRetainOriginalSpeedBonus() {

        RainbowCoin rainbow =
                createRainbowCoin();

        rainbow.applyEffect(context);

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );

        assertEquals(
                BASE_SPEED
                        + CoinType.RAINBOW_SPEED_BONUS,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );
    }

    // =====================================================
    // Conflicting speed effects
    // =====================================================

    // Test 8

    @Test
    void rainbowShouldReplaceActiveSlowMotion() {

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        RainbowCoin rainbow =
                createRainbowCoin();

        slowMotion.applyEffect(context);

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        rainbow.applyEffect(context);

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.RAINBOW)
        );
    }

    // Test 9

    @Test
    void slowMotionShouldReplaceActiveRainbow() {

        RainbowCoin rainbow =
                createRainbowCoin();

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        rainbow.applyEffect(context);

        assertEquals(
                13.0,
                effectiveSpeed,
                EPSILON
        );

        slowMotion.applyEffect(context);

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.RAINBOW
                )
        );

        assertTrue(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );
    }

    // =====================================================
    // Normal and Gold Coin interactions
    // =====================================================

    // Test 10

    @Test
    void normalAndGoldCoinsShouldPreserveActiveEffects() {

        ShieldCoin shield =
                createShieldCoin();

        SlowMotionCoin slowMotion =
                createSlowMotionCoin();

        Coin normal = new Coin(
                WIDTH,
                HEIGHT,
                snake,
                obstacle,
                randomSource
        );

        GoldCoin gold = new GoldCoin(
                WIDTH,
                HEIGHT,
                snake,
                obstacle,
                randomSource
        );

        shield.applyEffect(context);

        slowMotion.applyEffect(context);

        context.enableBorderWrapping();

        context.advance(
                Duration.ofSeconds(2)
        );

        PowerUpSnapshot before =
                context.snapshot();

        normal.applyEffect(context);

        assertEquals(
                before,
                context.snapshot()
        );

        gold.applyEffect(context);

        assertEquals(
                before,
                context.snapshot()
        );

        assertEquals(
                5,
                normal.getPoints()
        );

        assertEquals(
                15,
                gold.getPoints()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        assertTrue(
                effectiveWrapping
        );

        assertTrue(
                context.isShieldActive()
        );
    }

    // =====================================================
    // Repeated collection
    // =====================================================

    // Test 11

    @Test
    void collectingAnotherShieldShouldRefreshDuration() {

        ShieldCoin first =
                createShieldCoin();

        first.applyEffect(context);

        context.advance(
                Duration.ofSeconds(4)
        );

        assertEquals(
                Duration.ofSeconds(6),
                remaining(PowerUpType.SHIELD)
        );

        ShieldCoin second =
                createShieldCoin();

        second.applyEffect(context);

        assertEquals(
                Duration.ofSeconds(10),
                remaining(PowerUpType.SHIELD)
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        assertTrue(
                context.consumeShield()
        );

        assertFalse(
                context.consumeShield()
        );

        assertFalse(
                context.isShieldActive()
        );
    }

    // Test 12

    @Test
    void collectingAnotherSlowMotionShouldRefreshDuration() {

        SlowMotionCoin first =
                createSlowMotionCoin();

        first.applyEffect(context);

        context.advance(
                Duration.ofSeconds(3)
        );

        assertEquals(
                Duration.ofSeconds(5),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        SlowMotionCoin second =
                createSlowMotionCoin();

        second.applyEffect(context);

        assertEquals(
                Duration.ofSeconds(8),
                remaining(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                1,
                context.snapshot().effects().size()
        );

        assertEquals(
                5.2,
                effectiveSpeed,
                EPSILON
        );

        context.advance(
                Duration.ofSeconds(8)
        );

        assertFalse(
                context.snapshot().isActive(
                        PowerUpType.SLOW_MOTION
                )
        );

        assertEquals(
                BASE_SPEED,
                effectiveSpeed,
                EPSILON
        );
    }

    // =====================================================
    // Default constructors
    // =====================================================

    // Test 13

    @Test
    void shieldCoinDefaultConstructorShouldWork() {

        ShieldCoin shield =
                new ShieldCoin(
                        WIDTH,
                        HEIGHT,
                        snake,
                        obstacle
                );

        assertEquals(
                CoinType.SHIELD,
                shield.getType()
        );

        assertEquals(
                5,
                shield.getPoints()
        );

        assertEquals(
                GameResources.SHIELD_COIN,
                shield.getType().getImagePath()
        );

        assertNotNull(
                shield.getPos()
        );

        assertNotEquals(
                snake.getHead(),
                shield.getPos()
        );

        assertFalse(
                snake.getBody().contains(
                        shield.getPos()
                )
        );

        assertFalse(
                obstacle.getObstacles().contains(
                        shield.getPos()
                )
        );
    }

    // Test 14

    @Test
    void slowMotionCoinDefaultConstructorShouldWork() {

        SlowMotionCoin slowMotion =
                new SlowMotionCoin(
                        WIDTH,
                        HEIGHT,
                        snake,
                        obstacle
                );

        assertEquals(
                CoinType.SLOW_MOTION,
                slowMotion.getType()
        );

        assertEquals(
                5,
                slowMotion.getPoints()
        );

        assertEquals(
                GameResources.SLOW_MOTION_COIN,
                slowMotion.getType().getImagePath()
        );

        assertNotNull(
                slowMotion.getPos()
        );

        assertNotEquals(
                snake.getHead(),
                slowMotion.getPos()
        );

        assertFalse(
                snake.getBody().contains(
                        slowMotion.getPos()
                )
        );

        assertFalse(
                obstacle.getObstacles().contains(
                        slowMotion.getPos()
                )
        );
    }
}
