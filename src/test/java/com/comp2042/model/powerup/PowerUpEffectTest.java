
package com.comp2042.model.powerup;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpEffectTest {

    private final FakePowerUpContext context =
            new FakePowerUpContext();

    @Test
    void shouldApplyNoSpecialEffectForNormalCoin() {

        CoinType.NORMAL.applyEffect(context);

        assertTrue(context.speedBonuses.isEmpty());

        assertEquals(0, context.borderWrapRequests);

        assertEquals(0, context.obstacleRequests);
    }

    @Test
    void shouldApplyNoSpecialEffectForGoldCoin() {

        CoinType.GOLD.applyEffect(context);

        assertTrue(context.speedBonuses.isEmpty());

        assertEquals(0, context.borderWrapRequests);

        assertEquals(0, context.obstacleRequests);
    }

    @Test
    void shouldApplyRainbowSpeedBonus() {

        CoinType.RAINBOW.applyEffect(context);

        assertEquals(
                List.of(5.0),
                context.speedBonuses
        );

        assertEquals(0, context.borderWrapRequests);

        assertEquals(0, context.obstacleRequests);
    }

    @Test
    void shouldEnableBorderWrappingForBlueCoin() {

        CoinType.BLUE.applyEffect(context);

        assertTrue(context.speedBonuses.isEmpty());

        assertEquals(1, context.borderWrapRequests);

        assertEquals(0, context.obstacleRequests);
    }

    @Test
    void shouldRequestObstaclesForSilverCoin() {

        CoinType.SILVER.applyEffect(context);

        assertTrue(context.speedBonuses.isEmpty());

        assertEquals(0, context.borderWrapRequests);

        assertEquals(1, context.obstacleRequests);
    }

    @Test
    void shouldApplyEffectsIndependentlyAcrossContexts() {

        FakePowerUpContext secondContext =
                new FakePowerUpContext();

        CoinType.RAINBOW.applyEffect(context);

        CoinType.BLUE.applyEffect(secondContext);

        assertEquals(
                List.of(5.0),
                context.speedBonuses
        );

        assertEquals(
                0,
                context.borderWrapRequests
        );

        assertTrue(
                secondContext.speedBonuses.isEmpty()
        );

        assertEquals(
                1,
                secondContext.borderWrapRequests
        );
    }

    @Test
    void shouldRejectNullPowerUpContext() {

        assertThrows(
                NullPointerException.class,
                () -> CoinType.RAINBOW.applyEffect(null)
        );
    }

    // Test double for independent strategy testing.
    private static final class FakePowerUpContext
            implements PowerUpContext {

        private final List<Double> speedBonuses =
                new ArrayList<>();

        private int borderWrapRequests;

        private int obstacleRequests;

        @Override
        public void addSpeedBonus(double bonus) {

            speedBonuses.add(bonus);
        }

        @Override
        public void enableBorderWrapping() {

            borderWrapRequests++;
        }

        @Override
        public void generateObstacles() {

            obstacleRequests++;
        }
    }
}
