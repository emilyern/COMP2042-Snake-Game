
package com.comp2042.controller;

import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameConfig;

import com.comp2042.model.level.LevelRepository;

import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class LeaderboardSessionTest {

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    private MutableClock clock;

    private Game game;

    private LeaderboardSession session;

    @BeforeEach
    void setUp() {

        clock = new MutableClock(TIME);

        game = new Game(
                GameConfig.forEndlessDifficulty(
                        Difficulty.NORMAL
                )
        );

        session = new LeaderboardSession(
                game,
                clock
        );
    }

    private void collect(CoinType type) {

        game.addPoints(type.getPoints());

        game.incScore();
    }

    // Test 1

    @Test
    void newSessionShouldNotContainCompletedScore() {

        assertFalse(session.isCompleted());

        assertTrue(
                session.getCompletedScore().isEmpty()
        );
    }

    // Test 2

    @Test
    void shouldResolveEndlessNormalCategory() {

        assertEquals(
                LeaderboardCategory.endless(
                        Difficulty.NORMAL
                ),
                session.getCategory().orElseThrow()
        );
    }

    // Test 3

    @Test
    void shouldResolveAllEndlessDifficulties() {

        for (Difficulty difficulty
                : Difficulty.values()) {

            Game difficultyGame =
                    new Game(
                            GameConfig.forEndlessDifficulty(
                                    difficulty
                            )
                    );

            LeaderboardSession difficultySession =
                    new LeaderboardSession(
                            difficultyGame,
                            clock
                    );

            assertEquals(
                    LeaderboardCategory.endless(
                            difficulty
                    ),
                    difficultySession.getCategory()
                            .orElseThrow()
            );
        }
    }

    // Test 4

    @Test
    void shouldResolveAllAdventureLevels() {

        int levelNumber = 1;

        while (true) {

            Game adventureGame =
                    new Game(
                            GameConfig.forAdventureLevel(
                                    LevelRepository.getLevel(
                                            levelNumber
                                    )
                            )
                    );

            LeaderboardSession adventureSession =
                    new LeaderboardSession(
                            adventureGame,
                            clock
                    );

            assertEquals(
                    LeaderboardCategory.adventure(
                            levelNumber
                    ),
                    adventureSession.getCategory()
                            .orElseThrow()
            );

            if (LevelRepository.isFinalLevel(
                    levelNumber)) {

                break;
            }

            levelNumber++;
        }
    }

    // Test 5

    @Test
    void shouldCaptureFinalScoreAndCoinCount() {

        collect(CoinType.NORMAL);

        collect(CoinType.NORMAL);

        collect(CoinType.GOLD);

        CompletedScore result =
                session.finish().orElseThrow();

        assertEquals(25, result.score());

        assertEquals(3, result.coinsCollected());

        assertTrue(session.isCompleted());
    }

    // Test 6

    @Test
    void shouldPreserveOriginalGoldCoinScoring() {

        collect(CoinType.GOLD);

        CompletedScore result =
                session.finish().orElseThrow();

        assertEquals(15, result.score());

        assertEquals(1, result.coinsCollected());
    }

    // Test 7

    @Test
    void shouldPreservePowerUpCoinScoring() {

        collect(CoinType.SHIELD);

        collect(CoinType.SLOW_MOTION);

        collect(CoinType.RAINBOW);

        collect(CoinType.BLUE);

        CompletedScore result =
                session.finish().orElseThrow();

        assertEquals(20, result.score());

        assertEquals(4, result.coinsCollected());
    }

    // Test 8

    @Test
    void shouldCaptureActualCompletionTime() {

        collect(CoinType.NORMAL);

        clock.advanceSeconds(60);

        CompletedScore result =
                session.finish().orElseThrow();

        assertEquals(
                TIME.plusSeconds(60),
                result.achievedAt()
        );
    }

    // Test 9

    @Test
    void duplicateCompletionShouldReturnOriginalResult() {

        collect(CoinType.NORMAL);

        CompletedScore first =
                session.finish().orElseThrow();

        clock.advanceSeconds(100);

        CompletedScore second =
                session.finish().orElseThrow();

        assertSame(first, second);

        assertEquals(
                TIME,
                second.achievedAt()
        );
    }

    // Test 10

    @Test
    void completedResultShouldRemainImmutable() {

        collect(CoinType.GOLD);

        CompletedScore result =
                session.finish().orElseThrow();

        collect(CoinType.NORMAL);

        assertEquals(
                20,
                game.getScorePoints()
        );

        assertEquals(
                15,
                result.score()
        );

        assertEquals(
                1,
                result.coinsCollected()
        );

        assertEquals(
                result,
                session.getCompletedScore()
                        .orElseThrow()
        );
    }

    // Test 11

    @Test
    void shouldCaptureZeroScoreCompletion() {

        CompletedScore result =
                session.finish().orElseThrow();

        assertEquals(0, result.score());

        assertEquals(0, result.coinsCollected());

        assertTrue(session.isCompleted());
    }

    // Test 12

    @Test
    void resetShouldClearCompletedResult() {

        collect(CoinType.NORMAL);

        session.finish();

        session.reset();

        assertFalse(
                session.isCompleted()
        );

        assertTrue(
                session.getCompletedScore().isEmpty()
        );
    }

    // Test 13

    @Test
    void resetShouldPreserveLeaderboardCategory() {

        LeaderboardCategory before =
                session.getCategory().orElseThrow();

        collect(CoinType.NORMAL);

        session.finish();

        session.reset();

        assertEquals(
                before,
                session.getCategory().orElseThrow()
        );
    }

    // Test 14

    @Test
    void restartShouldCaptureNewIndependentResult() {

        collect(CoinType.GOLD);

        CompletedScore first =
                session.finish().orElseThrow();

        session.reset();

        game.resetScore();

        clock.advanceSeconds(100);

        collect(CoinType.NORMAL);

        CompletedScore second =
                session.finish().orElseThrow();

        assertNotEquals(first, second);

        assertEquals(15, first.score());

        assertEquals(5, second.score());

        assertEquals(1, second.coinsCollected());

        assertEquals(
                TIME.plusSeconds(100),
                second.achievedAt()
        );
    }

    // Test 15

    @Test
    void resetBeforeCompletionShouldBeSafe() {

        assertDoesNotThrow(
                session::reset
        );

        assertFalse(session.isCompleted());

        assertTrue(
                session.getCompletedScore().isEmpty()
        );
    }

    // Test 16

    @Test
    void scoreChangesShouldNotAutomaticallyCompleteSession() {

        collect(CoinType.GOLD);

        collect(CoinType.NORMAL);

        assertFalse(session.isCompleted());

        assertTrue(
                session.getCompletedScore().isEmpty()
        );
    }

    // Test 17

    @Test
    void independentSessionsShouldNotShareCompletionState() {

        LeaderboardSession secondSession =
                new LeaderboardSession(
                        game,
                        clock
                );

        collect(CoinType.GOLD);

        session.finish();

        assertTrue(session.isCompleted());

        assertFalse(
                secondSession.isCompleted()
        );

        assertTrue(
                secondSession.getCompletedScore()
                        .isEmpty()
        );
    }

    // Test 18

    @Test
    void adventureCompletionShouldCaptureFinalObjectiveScore() {

        Game adventureGame =
                new Game(
                        GameConfig.forAdventureLevel(
                                LevelRepository.getLevel(1)
                        )
                );

        LeaderboardSession adventureSession =
                new LeaderboardSession(
                        adventureGame,
                        clock
                );

        int target =
                LevelRepository.getLevel(1)
                        .coinTarget();

        for (int index = 0;
             index < target;
             index++) {

            adventureGame.addPoints(
                    CoinType.NORMAL.getPoints()
            );

            adventureGame.incScore();
        }

        assertTrue(adventureGame.gameWon());

        CompletedScore result =
                adventureSession.finish().orElseThrow();

        assertEquals(
                target * 5,
                result.score()
        );

        assertEquals(
                target,
                result.coinsCollected()
        );

        assertEquals(
                LeaderboardCategory.adventure(1),
                result.category()
        );
    }

    // Test 19

    @Test
    void shouldRejectNullGame() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardSession(
                        null,
                        clock
                )
        );
    }

    // Test 20

    @Test
    void shouldRejectNullClock() {

        assertThrows(
                NullPointerException.class,
                () -> new LeaderboardSession(
                        game,
                        null
                )
        );
    }

    // =====================================================
    // Deterministic clock
    // =====================================================

    private static final class MutableClock
            extends Clock {

        private Instant currentTime;

        private final ZoneId zone;

        private MutableClock(Instant currentTime) {

            this(currentTime, ZoneOffset.UTC);
        }

        private MutableClock(
                Instant currentTime,
                ZoneId zone) {

            this.currentTime =
                    Objects.requireNonNull(currentTime);

            this.zone =
                    Objects.requireNonNull(zone);
        }

        void advanceSeconds(long seconds) {

            currentTime =
                    currentTime.plusSeconds(seconds);
        }

        @Override
        public ZoneId getZone() {

            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {

            return new MutableClock(
                    currentTime,
                    zone
            );
        }

        @Override
        public Instant instant() {

            return currentTime;
        }
    }
}
