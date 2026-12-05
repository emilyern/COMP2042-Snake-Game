package com.comp2042.persistence;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Direction;
import com.comp2042.model.GameConfig;
import com.comp2042.model.GameMode;
import com.comp2042.model.GridPoint;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;

import com.comp2042.model.save.CoinSnapshot;
import com.comp2042.model.save.GameConfigurationSnapshot;
import com.comp2042.model.save.GameSnapshot;
import com.comp2042.model.save.PowerUpSaveState;
import com.comp2042.model.save.SavedGame;
import com.comp2042.model.save.SnakeSnapshot;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * F11 - Shared deterministic saved game test fixtures.
 */
final class SaveGameTestData {

    private static final Instant SAVE_TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private SaveGameTestData() {
    }

    static SavedGame adventure() {

        GameConfig config =
                GameConfig.forAdventureLevel(
                        LevelRepository.getLevel(1)
                );

        return create(
                config,
                0,
                0,
                List.of(),
                List.of(),
                0L
        );
    }

    static SavedGame endless() {

        GameConfig config =
                new GameConfig(
                        20,
                        20,
                        true,
                        Difficulty.NORMAL,
                        GameMode.ENDLESS
                );

        return create(
                config,
                25,
                2,
                List.of(
                        new GridPoint(2, 2),
                        new GridPoint(3, 2)
                ),
                List.of(),
                0L
        );
    }

    static SavedGame endlessWithPowerUps() {

        GameConfig config =
                new GameConfig(
                        20,
                        20,
                        true,
                        Difficulty.NORMAL,
                        GameMode.ENDLESS
                );

        return create(
                config,
                25,
                2,
                List.of(
                        new GridPoint(2, 2),
                        new GridPoint(3, 2)
                ),
                List.of(
                        new PowerUpSaveState(
                                PowerUpType.RAINBOW,
                                4_000_000_000L
                        ),
                        new PowerUpSaveState(
                                PowerUpType.GHOST,
                                3_000_000_000L
                        ),
                        new PowerUpSaveState(
                                PowerUpType.SHIELD,
                                7_000_000_000L
                        )
                ),
                0L
        );
    }

    static SavedGame endlessWithRecovery() {

        GameConfig config =
                new GameConfig(
                        20,
                        20,
                        true,
                        Difficulty.NORMAL,
                        GameMode.ENDLESS
                );

        return create(
                config,
                25,
                2,
                List.of(),
                List.of(
                        new PowerUpSaveState(
                                PowerUpType.GHOST,
                                3_000_000_000L
                        )
                ),
                450_000_000L
        );
    }

    static SavedGame withScore(
            SavedGame original,
            int updatedScore) {

        GameSnapshot previous =
                original.snapshot();

        GameSnapshot updated =
                new GameSnapshot(
                        previous.configuration(),
                        previous.snake(),
                        previous.coin(),
                        previous.obstacles(),
                        updatedScore,
                        previous.coinsCollected(),
                        previous.coinTarget(),
                        previous.movementRate(),
                        previous.activePowerUps(),
                        previous.shieldRecoveryNanos()
                );

        return original.withSnapshot(
                updated,
                original.savedAt().plusSeconds(60)
        );
    }

    private static SavedGame create(
            GameConfig config,
            int score,
            int coinsCollected,
            List<GridPoint> obstacles,
            List<PowerUpSaveState> effects,
            long recoveryNanos) {

        GameConfigurationSnapshot configuration =
                new GameConfigurationSnapshot(
                        config.getGameMode(),
                        config.getWidth(),
                        config.getHeight(),
                        config.isPowerUp(),
                        config.isBorderWrapping(),
                        config.getMovementRate(),
                        config.getDifficultyProfile(),
                        config.getLevelConfig()
                                .map(level -> level.levelNumber())
                                .orElse(0)
                );

        List<GridPoint> body =
                coinsCollected == 0
                        ? List.of(new GridPoint(5, 5))
                        : List.of(
                        new GridPoint(5, 5),
                        new GridPoint(5, 6),
                        new GridPoint(5, 7)
                );

        SnakeSnapshot snake =
                new SnakeSnapshot(
                        body,
                        Direction.UP,
                        Direction.UP,
                        false
                );

        CoinSnapshot coin =
                new CoinSnapshot(
                        new GridPoint(10, 10),
                        CoinType.NORMAL
                );

        int target = config.getLevelConfig()
                .map(level -> level.coinTarget())
                .orElse(
                        configuration.boardCapacity()
                                - 2
                                - obstacles.size()
                );

        double rate =
                configuration.baseMovementRate();

        if (effects.stream().anyMatch(
                effect -> effect.type() == PowerUpType.RAINBOW)) {

            rate += CoinType.RAINBOW_SPEED_BONUS;
        }

        if (effects.stream().anyMatch(
                effect -> effect.type() == PowerUpType.SLOW_MOTION)) {

            rate *= 0.65;
        }

        GameSnapshot snapshot =
                new GameSnapshot(
                        configuration,
                        snake,
                        coin,
                        obstacles,
                        score,
                        coinsCollected,
                        target,
                        rate,
                        effects,
                        recoveryNanos
                );

        return new SavedGame(
                UUID.fromString(
                        "18c06c8b-566d-4b3d-b693-4e1b8d5d5607"
                ),
                SAVE_TIME,
                snapshot
        );
    }
}