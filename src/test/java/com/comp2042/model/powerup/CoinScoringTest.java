
package com.comp2042.model.powerup;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;

import com.comp2042.util.RandomSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class CoinScoringTest {

    private Game game;

    private Obstacle obstacle;

    private Snake snake;

    private final RandomSource randomSource =
            bound -> 0;

    @BeforeEach
    void setUp() {

        game = new Game(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
        );

        obstacle = new Obstacle(
                game.getWidth(),
                game.getHeight()
        );

        snake = new Snake(
                game.getWidth(),
                game.getHeight(),
                game.isNoBorder(),
                obstacle
        );
    }

    @Test
    void normalCoinShouldAwardFivePoints() {

        Coin coin = new Coin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        assertEquals(
                CoinType.NORMAL,
                coin.getType()
        );

        assertEquals(5, coin.getPoints());

        game.addPoints(coin.getPoints());

        assertEquals(5, game.getScorePoints());
    }

    @Test
    void goldCoinShouldAwardFifteenPoints() {

        GoldCoin coin = new GoldCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        assertEquals(
                CoinType.GOLD,
                coin.getType()
        );

        assertEquals(
                15,
                coin.getPoints()
        );

        game.addPoints(coin.getPoints());

        assertEquals(
                15,
                game.getScorePoints()
        );
    }

    @Test
    void factoryShouldCreateGoldCoinWithFifteenPoints() {

        AtomicBoolean selectingType =
                new AtomicBoolean(true);

        CoinFactory factory = new CoinFactory(
                bound -> {

                    if (selectingType.getAndSet(false)) {

                        assertEquals(100, bound);

                        return 60;
                    }

                    return 0;
                }
        );

        Coin coin = factory.createCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                true
        );

        assertInstanceOf(
                GoldCoin.class,
                coin
        );

        assertEquals(
                CoinType.GOLD,
                coin.getType()
        );

        assertEquals(
                15,
                coin.getPoints()
        );
    }

    @Test
    void goldCoinShouldAddFifteenToExistingScore() {

        game.addPoints(20);

        GoldCoin gold = new GoldCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        game.addPoints(gold.getPoints());

        assertEquals(
                35,
                game.getScorePoints()
        );
    }

    @Test
    void goldCoinShouldCountAsOneCollectedCoin() {

        GoldCoin coin = new GoldCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        game.addPoints(coin.getPoints());

        game.incScore();

        assertEquals(
                15,
                game.getScorePoints()
        );

        assertEquals(
                1,
                game.getCollectedCoinCount()
        );
    }

    @Test
    void shieldCoinShouldAwardFivePoints() {

        ShieldCoin coin = new ShieldCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        assertEquals(5, coin.getPoints());
    }

    @Test
    void slowMotionCoinShouldAwardFivePoints() {

        SlowMotionCoin coin = new SlowMotionCoin(
                game.getWidth(),
                game.getHeight(),
                snake,
                obstacle,
                randomSource
        );

        assertEquals(5, coin.getPoints());
    }
}
