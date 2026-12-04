
package com.comp2042.event;

import com.comp2042.controller.GameLoop;
import com.comp2042.controller.PlaybackControl;

import com.comp2042.model.GameState;
import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameEventIntegrationTest {

    private final TestSession session =
            new TestSession();

    // R13 - Game-start notification.

    @Test
    void shouldPublishGameStartedOnlyOnce() {

        session.start();

        session.start();

        session.start();

        assertEquals(
                List.of(GameEventType.GAME_STARTED),
                session.eventTypes()
        );

        GameEvent event = session.events.get(0);

        assertEquals(
                GameState.RUNNING,
                event.state()
        );
    }

    // R13 - Rejected lifecycle operations.

    @Test
    void shouldNotPublishPauseEventBeforeGameStarts() {

        session.pauseOrResume();

        assertTrue(session.events.isEmpty());

        assertEquals(
                GameState.READY,
                session.playbackControl.getState()
        );
    }

    // R13 - Pause and resume notifications.

    @Test
    void shouldPublishPauseAndResumeEvents() {

        session.start();

        session.pauseOrResume();

        session.pauseOrResume();

        assertEquals(
                List.of(
                        GameEventType.GAME_STARTED,
                        GameEventType.GAME_PAUSED,
                        GameEventType.GAME_RESUMED
                ),
                session.eventTypes()
        );

        assertEquals(
                GameState.PAUSED,
                session.events.get(1).state()
        );

        assertEquals(
                GameState.RUNNING,
                session.events.get(2).state()
        );
    }

    // R13 - Normal movement presentation.

    @Test
    void shouldPublishPresentationAfterNormalMovement() {

        session.start();

        session.events.clear();

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        GameEventType.PRESENTATION_UPDATED
                ),
                session.eventTypes()
        );

        GameEvent event = session.events.get(0);

        assertEquals(0, event.score());

        assertFalse(event.won());

        assertFalse(event.dead());
    }

    // R13 - Coin collection and score notification.

    @Test
    void shouldPublishCoinAndScoreEventsAfterCollection() {

        session.start();

        session.events.clear();

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        GameEventType.COIN_COLLECTED,
                        GameEventType.SCORE_CHANGED,
                        GameEventType.PRESENTATION_UPDATED
                ),
                session.eventTypes()
        );

        GameEvent coinEvent =
                session.events.get(0);

        assertEquals(
                CoinType.GOLD,
                coinEvent.coinType()
        );

        assertEquals(
                15,
                coinEvent.score()
        );

        GameEvent scoreEvent =
                session.events.get(1);

        assertEquals(
                15,
                scoreEvent.score()
        );

        assertNull(
                scoreEvent.coinType()
        );

        assertEquals(
                15,
                session.score
        );
    }

    // B03/R13 - Final winning presentation
    // must occur before the terminal notification.

    @Test
    void shouldPublishWinningEventOnlyOnce() {

        session.winThreshold = 1;

        session.start();

        session.events.clear();

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        GameEventType.COIN_COLLECTED,
                        GameEventType.SCORE_CHANGED,
                        GameEventType.PRESENTATION_UPDATED,
                        GameEventType.GAME_WON
                ),
                session.eventTypes()
        );

        GameEvent presentationEvent =
                session.events.get(2);

        assertTrue(
                presentationEvent.won()
        );

        GameEvent winningEvent =
                session.events.get(3);

        assertTrue(winningEvent.won());

        assertFalse(winningEvent.dead());

        assertEquals(
                GameState.FINISHED,
                winningEvent.state()
        );

        assertEquals(
                15,
                winningEvent.score()
        );

        // Repeated ticks must not publish another win.
        session.gameLoop.tick();

        session.gameLoop.tick();

        assertEquals(
                4,
                session.events.size()
        );
    }

    // B15/R13 - Fatal movement notification.

    @Test
    void shouldPublishGameOverEventOnlyOnce() {

        session.start();

        session.events.clear();

        session.dieOnMovement = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        GameEventType.PRESENTATION_UPDATED,
                        GameEventType.GAME_OVER
                ),
                session.eventTypes()
        );

        GameEvent gameOverEvent =
                session.events.get(1);

        assertTrue(gameOverEvent.dead());

        assertFalse(gameOverEvent.won());

        assertEquals(
                GameState.FINISHED,
                gameOverEvent.state()
        );

        session.gameLoop.tick();

        session.gameLoop.tick();

        assertEquals(
                2,
                session.events.size()
        );
    }

    // B10/R13 - Placement exhaustion must not
    // incorrectly produce a victory or loss event.

    @Test
    void shouldNotPublishFalseOutcomeAfterPlacementExhaustion() {

        session.start();

        session.events.clear();

        session.collectCoin = true;

        session.exhaustPlacement = true;

        session.gameLoop.tick();

        assertEquals(
                List.of(
                        GameEventType.COIN_COLLECTED,
                        GameEventType.SCORE_CHANGED,
                        GameEventType.PRESENTATION_UPDATED
                ),
                session.eventTypes()
        );

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );

        assertFalse(
                session.eventTypes().contains(
                        GameEventType.GAME_WON
                )
        );

        assertFalse(
                session.eventTypes().contains(
                        GameEventType.GAME_OVER
                )
        );
    }

    // R13 - Reset after completing a game.

    @Test
    void shouldPublishResetAfterScoreAndStateAreRestored() {

        session.winThreshold = 1;

        session.start();

        session.collectCoin = true;

        session.gameLoop.tick();

        assertEquals(
                GameState.FINISHED,
                session.playbackControl.getState()
        );

        session.events.clear();

        session.reset();

        assertEquals(
                List.of(
                        GameEventType.PRESENTATION_UPDATED,
                        GameEventType.SCORE_CHANGED,
                        GameEventType.GAME_RESET
                ),
                session.eventTypes()
        );

        GameEvent resetEvent =
                session.events.get(2);

        assertEquals(
                0,
                resetEvent.score()
        );

        assertEquals(
                GameState.READY,
                resetEvent.state()
        );

        assertFalse(resetEvent.won());

        assertFalse(resetEvent.dead());
    }

    // R13 - Reset without an actual score change.

    @Test
    void shouldNotPublishScoreChangedWhenResettingZeroScore() {

        session.reset();

        assertEquals(
                List.of(
                        GameEventType.PRESENTATION_UPDATED,
                        GameEventType.GAME_RESET
                ),
                session.eventTypes()
        );

        assertFalse(
                session.eventTypes().contains(
                        GameEventType.SCORE_CHANGED
                )
        );
    }

    // B14/R13 - Disposal and observer cleanup.

    @Test
    void shouldPublishDisposalOnceAndClearSubscriptions() {

        session.start();

        session.events.clear();

        session.dispose();

        session.dispose();

        assertEquals(
                List.of(GameEventType.GAME_DISPOSED),
                session.eventTypes()
        );

        assertEquals(
                GameState.DISPOSED,
                session.events.get(0).state()
        );

        for (GameEventType type
                : GameEventType.values()) {

            assertEquals(
                    0,
                    session.dispatcher.listenerCount(type)
            );
        }

        // No gameplay notification after disposal.
        session.gameLoop.tick();

        session.start();

        assertEquals(
                1,
                session.events.size()
        );
    }

    // R13 - Session-specific event subscriptions.

    @Test
    void shouldKeepEventSessionsIndependent() {

        TestSession secondSession =
                new TestSession();

        session.start();

        session.collectCoin = true;

        session.gameLoop.tick();

        assertFalse(
                session.events.isEmpty()
        );

        assertTrue(
                secondSession.events.isEmpty()
        );

        session.dispose();

        secondSession.start();

        assertEquals(
                List.of(GameEventType.GAME_STARTED),
                secondSession.eventTypes()
        );

        assertEquals(
                1,
                secondSession.dispatcher.listenerCount(
                        GameEventType.GAME_STARTED
                )
        );
    }

    // R13 - Published events must retain their
    // original values after gameplay changes.

    @Test
    void shouldPreservePreviouslyPublishedEventSnapshots() {

        session.start();

        session.events.clear();

        session.collectCoin = true;

        session.gameLoop.tick();

        GameEvent firstCoinEvent =
                session.events.get(0);

        assertEquals(
                15,
                firstCoinEvent.score()
        );

        session.gameLoop.tick();

        assertEquals(
                30,
                session.score
        );

        // The old event must remain unchanged.
        assertEquals(
                15,
                firstCoinEvent.score()
        );

        assertEquals(
                CoinType.GOLD,
                firstCoinEvent.coinType()
        );

        assertEquals(
                GameState.RUNNING,
                firstCoinEvent.state()
        );

        assertFalse(
                firstCoinEvent.won()
        );
    }

    // =====================================================
    // Test session - Simulate gameplay without JavaFX
    // =====================================================

    private static final class TestSession {

        private final List<GameEvent> events =
                new ArrayList<>();

        private int score;

        private int collectedCoins;

        private int winThreshold = 2;

        private boolean collectCoin;

        private boolean dead;

        private boolean dieOnMovement;

        private boolean exhaustPlacement;

        private boolean placementExhausted;

        private final GameEventDispatcher dispatcher =
                new GameEventDispatcher();

        private final PlaybackControl playbackControl =
                new PlaybackControl(
                        () -> {},
                        () -> {},
                        () -> {}
                );

        private final GameEventPublisher publisher =
                new GameEventPublisher(
                        dispatcher,
                        () -> score,
                        playbackControl::getState,
                        this::gameWon,
                        () -> dead
                );

        private final GameLoop gameLoop =
                new GameLoop(
                        this::checkTermination,
                        this::moveSnake,
                        this::applyPowerUp,
                        this::incrementCollectionScore,
                        this::gameWon,
                        this::spawnCoin,
                        this::completeTick
                );

        private TestSession() {

            // Register observers for all supported events.
            GameEventListener listener = events::add;

            for (GameEventType type
                    : GameEventType.values()) {

                dispatcher.subscribe(
                        type,
                        listener
                );
            }
        }

        private List<GameEventType> eventTypes() {

            return events.stream()
                    .map(GameEvent::type)
                    .toList();
        }

        private boolean gameWon() {

            return collectedCoins >= winThreshold;
        }

        private boolean gameFinished() {

            return dead
                    || gameWon()
                    || placementExhausted
                    || playbackControl.isDisposed();
        }

        private void start() {

            GameState previous =
                    playbackControl.getState();

            playbackControl.onArrow(
                    gameFinished()
            );

            publisher.publishTransition(
                    previous
            );
        }

        private void pauseOrResume() {

            GameState previous =
                    playbackControl.getState();

            playbackControl.onPauseKey(
                    gameFinished()
            );

            publisher.publishTransition(
                    previous
            );
        }

        private boolean checkTermination() {

            GameState previous =
                    playbackControl.getState();

            boolean terminated =
                    playbackControl.checkFinished(
                            gameFinished()
                    );

            publisher.publishTransition(
                    previous
            );

            return terminated;
        }

        private boolean moveSnake() {

            if (dieOnMovement) {

                dead = true;

                return false;
            }

            return collectCoin;
        }

        private void applyPowerUp() {

            // Simulate collecting a gold coin.
            score += 15;
        }

        private void incrementCollectionScore() {

            collectedCoins++;

            publisher.coinCollected(
                    CoinType.GOLD
            );

            publisher.publish(
                    GameEventType.SCORE_CHANGED
            );
        }

        private void spawnCoin() {

            if (exhaustPlacement) {

                placementExhausted = true;

                GameState previous =
                        playbackControl.getState();

                playbackControl.checkFinished(true);

                publisher.publishTransition(
                        previous
                );
            }
        }

        private void completeTick(
                boolean wonAfterCollection) {

            GameState previous =
                    playbackControl.getState();

            playbackControl.completeTick(
                    () -> publisher.publish(
                            GameEventType.PRESENTATION_UPDATED
                    ),
                    this::gameFinished
            );

            publisher.publishTransition(
                    previous
            );
        }

        private void reset() {

            if (playbackControl.isDisposed()) {

                return;
            }

            int previousScore = score;

            playbackControl.reset();

            score = 0;

            collectedCoins = 0;

            dead = false;

            collectCoin = false;

            dieOnMovement = false;

            placementExhausted = false;

            exhaustPlacement = false;

            publisher.publish(
                    GameEventType.PRESENTATION_UPDATED
            );

            if (previousScore != score) {

                publisher.publish(
                        GameEventType.SCORE_CHANGED
                );
            }

            publisher.publish(
                    GameEventType.GAME_RESET
            );
        }

        private void dispose() {

            if (playbackControl.dispose()) {

                try {

                    publisher.publish(
                            GameEventType.GAME_DISPOSED
                    );

                } finally {

                    dispatcher.clear();
                }
            }
        }
    }
}
