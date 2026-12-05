package com.comp2042.audio;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.util.GameLogger;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F10 / F11 - Gameplay audio feedback.
 *
 * Restored gameplay can initialise its score baseline
 * without replaying previously earned achievements.
 */
public final class AudioEventListener {

    private static final Logger LOGGER =
            GameLogger.getLogger(AudioEventListener.class);

    private final AudioManager audioManager;

    private OptionalInt savedHighScore;

    private boolean highScoreAnnounced;

    private boolean finished;

    private boolean disposed;

    public AudioEventListener(
            AudioManager audioManager,
            OptionalInt savedHighScore) {

        this.audioManager =
                Objects.requireNonNull(audioManager);

        this.savedHighScore =
                validateHighScore(savedHighScore);
    }

    // =====================================================
    // Coin collection
    // =====================================================

    public void onCoinCollected(CoinType coinType) {

        Objects.requireNonNull(coinType);

        if (finished || disposed) {

            return;
        }

        SoundEffect effect = switch (coinType) {

            case NORMAL ->
                    SoundEffect.NORMAL_COIN;

            case GOLD ->
                    SoundEffect.GOLD_COIN;

            case RAINBOW, BLUE, SILVER, SHIELD, SLOW_MOTION ->
                    SoundEffect.POWER_UP;
        };

        playSafely(effect);
    }

    // =====================================================
    // Shield protection
    // =====================================================

    public void onShieldHit() {

        if (!finished && !disposed) {

            playSafely(SoundEffect.SHIELD_HIT);
        }
    }

    // =====================================================
    // High score achievement
    // =====================================================

    public void onScoreChanged(int score) {

        if (score < 0) {

            throw new IllegalArgumentException(
                    "Score must not be negative"
            );
        }

        if (finished
                || disposed
                || highScoreAnnounced
                || savedHighScore.isEmpty()) {

            return;
        }

        if (score > savedHighScore.getAsInt()) {

            highScoreAnnounced = true;

            playSafely(
                    SoundEffect.NEW_HIGH_SCORE
            );
        }
    }

    // =====================================================
    // F11 - Restore score without playing sound
    // =====================================================

    public void restoreScoreBaseline(int restoredScore) {

        if (restoredScore < 0) {

            throw new IllegalArgumentException(
                    "Restored score must not be negative"
            );
        }

        if (finished || disposed) {

            throw new IllegalStateException(
                    "Cannot restore audio state "
                            + "for an inactive session"
            );
        }

        // The restored score may already have exceeded
        // the currently saved leaderboard high score.
        // Do not announce that achievement again.

        if (savedHighScore.isPresent()
                && restoredScore
                > savedHighScore.getAsInt()) {

            highScoreAnnounced = true;
        }
    }

    // =====================================================
    // Game completion
    // =====================================================

    public void onGameFinished(boolean victory) {

        if (finished || disposed) {

            return;
        }

        finished = true;

        stopGameplayMusicSafely();

        playSafely(
                victory
                        ? SoundEffect.VICTORY
                        : SoundEffect.GAME_OVER
        );
    }

    // =====================================================
    // Game restart
    // =====================================================

    public void onGameReset(OptionalInt newHighScore) {

        if (disposed) {

            return;
        }

        savedHighScore =
                validateHighScore(newHighScore);

        highScoreAnnounced = false;

        finished = false;

        stopEffectsSafely();
    }

    // =====================================================
    // Session disposal
    // =====================================================

    public void onGameDisposed() {

        if (disposed) {

            return;
        }

        disposed = true;

        stopGameplayMusicSafely();

        stopEffectsSafely();
    }

    // =====================================================
    // Audio failure isolation
    // =====================================================

    private void playSafely(SoundEffect effect) {

        try {

            audioManager.playEffect(effect);

        } catch (RuntimeException | LinkageError exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to play gameplay sound: " + effect,
                    exception
            );
        }
    }

    private void stopGameplayMusicSafely() {

        try {

            if (audioManager.getCurrentTrack()
                    .filter(track ->
                            track == MusicTrack.GAMEPLAY
                    )
                    .isPresent()) {

                audioManager.stopMusic();
            }

        } catch (RuntimeException | LinkageError exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to stop gameplay music",
                    exception
            );
        }
    }

    private void stopEffectsSafely() {

        try {

            audioManager.stopEffects();

        } catch (RuntimeException | LinkageError exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to stop gameplay sounds",
                    exception
            );
        }
    }

    private static OptionalInt validateHighScore(
            OptionalInt highScore) {

        Objects.requireNonNull(highScore);

        if (highScore.isPresent()
                && highScore.getAsInt() < 0) {

            throw new IllegalArgumentException(
                    "High score must not be negative"
            );
        }

        return highScore;
    }
}