
package com.comp2042.audio;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class AudioEventListenerTest {

    private FakeAudioService audioService;

    private AudioManager audioManager;

    private AudioEventListener listener;

    @BeforeEach
    void setUp() {

        audioService =
                new FakeAudioService();

        audioManager =
                new AudioManager(audioService);

        listener =
                new AudioEventListener(
                        audioManager,
                        OptionalInt.of(100)
                );
    }

    private List<SoundEffect> playedEffects() {

        return audioService.getEffectHistory()
                .stream()
                .map(FakeAudioService.EffectPlayback::effect)
                .toList();
    }

    // =====================================================
    // Constructor validation
    // =====================================================

    // Test 1

    @Test
    void shouldRejectNullAudioManager() {

        assertThrows(
                NullPointerException.class,
                () -> new AudioEventListener(
                        null,
                        OptionalInt.of(100)
                )
        );
    }

    // Test 2

    @Test
    void shouldRejectInvalidHighScoreReference() {

        assertThrows(
                NullPointerException.class,
                () -> new AudioEventListener(
                        audioManager,
                        null
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AudioEventListener(
                        audioManager,
                        OptionalInt.of(-1)
                )
        );
    }

    // =====================================================
    // Coin sound effects
    // =====================================================

    // Test 3

    @Test
    void normalCoinShouldPlayNormalCoinSound() {

        listener.onCoinCollected(
                CoinType.NORMAL
        );

        assertEquals(
                List.of(SoundEffect.NORMAL_COIN),
                playedEffects()
        );
    }

    // Test 4

    @Test
    void goldCoinShouldPlayGoldCoinSound() {

        listener.onCoinCollected(
                CoinType.GOLD
        );

        assertEquals(
                List.of(SoundEffect.GOLD_COIN),
                playedEffects()
        );
    }

    // Test 5

    @Test
    void allSpecialCoinsShouldPlayPowerUpSound() {

        CoinType[] specialCoins = {

                CoinType.RAINBOW,

                CoinType.BLUE,

                CoinType.SILVER,

                CoinType.SHIELD,

                CoinType.SLOW_MOTION
        };

        for (CoinType coinType : specialCoins) {

            listener.onCoinCollected(coinType);
        }

        assertEquals(
                5,
                playedEffects().size()
        );

        assertTrue(
                playedEffects()
                        .stream()
                        .allMatch(effect ->
                                effect == SoundEffect.POWER_UP
                        )
        );
    }

    // Test 6

    @Test
    void consecutiveCoinsShouldProduceSeparateFeedback() {

        listener.onCoinCollected(CoinType.NORMAL);

        listener.onCoinCollected(CoinType.GOLD);

        listener.onCoinCollected(CoinType.BLUE);

        listener.onCoinCollected(CoinType.NORMAL);

        assertEquals(
                List.of(
                        SoundEffect.NORMAL_COIN,
                        SoundEffect.GOLD_COIN,
                        SoundEffect.POWER_UP,
                        SoundEffect.NORMAL_COIN
                ),
                playedEffects()
        );
    }

    // Test 7

    @Test
    void shouldRejectNullCoinType() {

        assertThrows(
                NullPointerException.class,
                () -> listener.onCoinCollected(null)
        );

        assertTrue(playedEffects().isEmpty());
    }

    // =====================================================
    // Shield feedback
    // =====================================================

    // Test 8

    @Test
    void shieldHitShouldPlayProtectionSound() {

        listener.onShieldHit();

        assertEquals(
                List.of(SoundEffect.SHIELD_HIT),
                playedEffects()
        );
    }

    // Test 9

    @Test
    void shieldActivationAndCollisionShouldUseDifferentSounds() {

        listener.onCoinCollected(
                CoinType.SHIELD
        );

        listener.onShieldHit();

        assertEquals(
                List.of(
                        SoundEffect.POWER_UP,
                        SoundEffect.SHIELD_HIT
                ),
                playedEffects()
        );
    }

    // =====================================================
    // High score feedback
    // =====================================================

    // Test 10

    @Test
    void scoreBelowRecordShouldNotPlayAchievementSound() {

        listener.onScoreChanged(5);

        listener.onScoreChanged(50);

        listener.onScoreChanged(99);

        assertTrue(playedEffects().isEmpty());
    }

    // Test 11

    @Test
    void equalScoreShouldNotPlayAchievementSound() {

        listener.onScoreChanged(100);

        assertTrue(playedEffects().isEmpty());
    }

    // Test 12

    @Test
    void exceedingRecordShouldPlayAchievementSound() {

        listener.onScoreChanged(101);

        assertEquals(
                List.of(
                        SoundEffect.NEW_HIGH_SCORE
                ),
                playedEffects()
        );
    }

    // Test 13

    @Test
    void achievementSoundShouldPlayOnlyOncePerSession() {

        listener.onScoreChanged(101);

        listener.onScoreChanged(105);

        listener.onScoreChanged(120);

        listener.onScoreChanged(150);

        assertEquals(
                List.of(SoundEffect.NEW_HIGH_SCORE),
                playedEffects()
        );
    }

    // Test 14

    @Test
    void firstPositiveRecordShouldTriggerAchievementSound() {

        AudioEventListener firstRecordListener =
                new AudioEventListener(
                        audioManager,
                        OptionalInt.of(0)
                );

        firstRecordListener.onScoreChanged(0);

        assertTrue(playedEffects().isEmpty());

        firstRecordListener.onScoreChanged(5);

        assertEquals(
                List.of(SoundEffect.NEW_HIGH_SCORE),
                playedEffects()
        );
    }

    // Test 15

    @Test
    void unavailableLeaderboardShouldNotAnnounceRecord() {

        AudioEventListener unavailableListener =
                new AudioEventListener(
                        audioManager,
                        OptionalInt.empty()
                );

        unavailableListener.onCoinCollected(
                CoinType.NORMAL
        );

        unavailableListener.onScoreChanged(500);

        assertEquals(
                List.of(SoundEffect.NORMAL_COIN),
                playedEffects()
        );
    }

    // Test 16

    @Test
    void shouldRejectNegativeScore() {

        assertThrows(
                IllegalArgumentException.class,
                () -> listener.onScoreChanged(-1)
        );

        assertTrue(playedEffects().isEmpty());
    }

    // =====================================================
    // Game completion
    // =====================================================

    // Test 17

    @Test
    void unsuccessfulGameEndingShouldPlayGameOverSound() {

        listener.onGameFinished(false);

        assertEquals(
                List.of(SoundEffect.GAME_OVER),
                playedEffects()
        );
    }

    // Test 18

    @Test
    void successfulGameEndingShouldPlayVictorySound() {

        listener.onGameFinished(true);

        assertEquals(
                List.of(SoundEffect.VICTORY),
                playedEffects()
        );
    }

    // Test 19

    @Test
    void repeatedCompletionShouldNotPlayDuplicateSounds() {

        listener.onGameFinished(false);

        listener.onGameFinished(false);

        listener.onGameFinished(true);

        assertEquals(
                List.of(SoundEffect.GAME_OVER),
                playedEffects()
        );
    }

    // Test 20

    @Test
    void finishedSessionShouldIgnoreFurtherGameplaySounds() {

        listener.onGameFinished(true);

        listener.onCoinCollected(CoinType.GOLD);

        listener.onShieldHit();

        listener.onScoreChanged(500);

        assertEquals(
                List.of(SoundEffect.VICTORY),
                playedEffects()
        );
    }

    // =====================================================
    // Game restart
    // =====================================================

    // Test 21

    @Test
    void resetShouldAllowGameplaySoundEffectsAgain() {

        listener.onGameFinished(false);

        listener.onGameReset(
                OptionalInt.of(100)
        );

        listener.onCoinCollected(
                CoinType.NORMAL
        );

        assertEquals(
                List.of(
                        SoundEffect.GAME_OVER,
                        SoundEffect.NORMAL_COIN
                ),
                playedEffects()
        );

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // Test 22

    @Test
    void resetShouldReloadRecordAndResetAchievementState() {

        listener.onScoreChanged(105);

        listener.onGameFinished(false);

        listener.onGameReset(
                OptionalInt.of(200)
        );

        listener.onScoreChanged(150);

        listener.onScoreChanged(200);

        listener.onScoreChanged(205);

        assertEquals(
                List.of(
                        SoundEffect.NEW_HIGH_SCORE,
                        SoundEffect.GAME_OVER,
                        SoundEffect.NEW_HIGH_SCORE
                ),
                playedEffects()
        );
    }

    // Test 23

    @Test
    void resetWithUnavailableLeaderboardShouldSuppressAchievement() {

        listener.onGameReset(
                OptionalInt.empty()
        );

        listener.onScoreChanged(500);

        assertTrue(playedEffects().isEmpty());
    }

    // Test 24

    @Test
    void resetShouldRejectInvalidRecordReferences() {

        assertThrows(
                NullPointerException.class,
                () -> listener.onGameReset(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> listener.onGameReset(
                        OptionalInt.of(-5)
                )
        );

        listener.onScoreChanged(101);

        assertEquals(
                List.of(SoundEffect.NEW_HIGH_SCORE),
                playedEffects()
        );
    }

    // =====================================================
    // Audio settings
    // =====================================================

    // Test 25

    @Test
    void disabledEffectsShouldSuppressAllGameplaySounds() {

        audioManager.setSoundEffectsEnabled(false);

        listener.onCoinCollected(CoinType.NORMAL);

        listener.onCoinCollected(CoinType.GOLD);

        listener.onCoinCollected(CoinType.SHIELD);

        listener.onShieldHit();

        listener.onScoreChanged(101);

        listener.onGameFinished(false);

        assertTrue(playedEffects().isEmpty());
    }

    // Test 26

    @Test
    void gameplaySoundsShouldUseConfiguredVolume() {

        audioManager.setSoundEffectsVolume(0.35);

        listener.onCoinCollected(CoinType.GOLD);

        listener.onShieldHit();

        listener.onGameFinished(true);

        assertEquals(
                3,
                audioService.getEffectHistory().size()
        );

        for (FakeAudioService.EffectPlayback playback
                : audioService.getEffectHistory()) {

            assertEquals(
                    0.35,
                    playback.volume()
            );
        }
    }

    // =====================================================
    // Session disposal
    // =====================================================

    // Test 27

    @Test
    void disposalShouldStopActiveEffectsOnlyOnce() {

        listener.onCoinCollected(
                CoinType.NORMAL
        );

        listener.onGameDisposed();

        listener.onGameDisposed();

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // Test 28

    @Test
    void disposedSessionShouldIgnoreNewAudioEvents() {

        listener.onGameDisposed();

        listener.onCoinCollected(CoinType.GOLD);

        listener.onShieldHit();

        listener.onScoreChanged(500);

        listener.onGameFinished(true);

        listener.onGameReset(
                OptionalInt.of(100)
        );

        listener.onCoinCollected(CoinType.NORMAL);

        assertTrue(playedEffects().isEmpty());

        assertEquals(
                1,
                audioService.getStopEffectsCount()
        );
    }

    // Test 29

    @Test
    void disposalShouldNotCloseSharedAudioManager() {

        listener.onGameDisposed();

        assertFalse(audioManager.isClosed());

        assertFalse(audioService.isClosed());

        AudioEventListener newSession =
                new AudioEventListener(
                        audioManager,
                        OptionalInt.of(100)
                );

        newSession.onCoinCollected(
                CoinType.GOLD
        );

        assertEquals(
                List.of(SoundEffect.GOLD_COIN),
                playedEffects()
        );
    }

    // =====================================================
    // Audio failure isolation
    // =====================================================

    private static final class FailingAudioService
            implements AudioService {

        @Override
        public void playEffect(
                SoundEffect effect,
                double volume) {

            throw new IllegalStateException(
                    "Simulated playback failure"
            );
        }

        @Override
        public void playMusic(
                MusicTrack track,
                double volume) {
        }

        @Override
        public void pauseMusic() {
        }

        @Override
        public void resumeMusic() {
        }

        @Override
        public void stopMusic() {
        }

        @Override
        public void setMusicVolume(double volume) {
        }

        @Override
        public void stopEffects() {

            throw new UnsatisfiedLinkError(
                    "Simulated native audio failure"
            );
        }

        @Override
        public void close() {
        }
    }

    // Test 30

    @Test
    void audioPlaybackFailuresShouldNotInterruptGameplay() {

        AudioEventListener failingListener =
                new AudioEventListener(
                        new AudioManager(
                                new FailingAudioService()
                        ),
                        OptionalInt.of(100)
                );

        assertDoesNotThrow(
                () -> failingListener.onCoinCollected(
                        CoinType.NORMAL
                )
        );

        assertDoesNotThrow(
                failingListener::onShieldHit
        );

        assertDoesNotThrow(
                () -> failingListener.onScoreChanged(101)
        );

        assertDoesNotThrow(
                () -> failingListener.onGameFinished(false)
        );
    }

    // Test 31

    @Test
    void audioCleanupFailuresShouldNotPreventResetOrDisposal() {

        AudioEventListener failingListener =
                new AudioEventListener(
                        new AudioManager(
                                new FailingAudioService()
                        ),
                        OptionalInt.of(100)
                );

        assertDoesNotThrow(
                () -> failingListener.onGameReset(
                        OptionalInt.of(200)
                )
        );

        assertDoesNotThrow(
                failingListener::onGameDisposed
        );

        assertDoesNotThrow(
                failingListener::onGameDisposed
        );
    }
}
