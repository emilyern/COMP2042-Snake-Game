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
 * <p>Provides sound effects for coin collection,
 * Shield protection, high score achievements and
 * gameplay completion.</p>
 *
 * <p>Maintains session-specific notification state to
 * prevent repeated achievement and completion sounds.</p>
 *
 * <p>Restored gameplay can initialise its score baseline
 * without replaying previously earned achievements.</p>
 *
 * <p>Audio playback is delegated to {@link AudioManager}.
 * Runtime and linkage failures are isolated from
 * gameplay operations.</p>
 *
 * <p>This listener does not modify gameplay scores,
 * activate power-ups or determine gameplay outcomes.</p>
 *
 * @see AudioManager
 * @see SoundEffect
 * @see CoinType
 */
public final class AudioEventListener {

    /** Logger used to report gameplay audio failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(AudioEventListener.class);

    /** Audio manager responsible for playback coordination. */
    private final AudioManager audioManager;

    /**
     * Saved leaderboard score used for achievement comparison.
     *
     * <p>An empty optional indicates that the saved high
     * score is unavailable.</p>
     */
    private OptionalInt savedHighScore;

    /** Whether the high score achievement has already been announced. */
    private boolean highScoreAnnounced;

    /** Whether the current gameplay attempt has finished. */
    private boolean finished;

    /** Whether this gameplay audio listener has been disposed. */
    private boolean disposed;

    /**
     * Creates an audio listener for a gameplay session.
     *
     * <p>The saved high score provides the reference
     * for detecting a new category record.</p>
     *
     * @param audioManager the manager responsible for audio playback
     * @param savedHighScore the saved high score, or an empty optional
     *                       when the record is unavailable
     * @throws NullPointerException if either argument is null
     * @throws IllegalArgumentException if the saved high score is negative
     */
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

    /**
     * Plays the sound effect associated with a collected coin.
     *
     * <p>Normal and Gold Coins have individual sound effects.
     * Other special coins share the power-up collection sound.</p>
     *
     * <p>Coin collection notifications are ignored after
     * gameplay completion or session disposal.</p>
     *
     * @param coinType the type of coin collected
     * @throws NullPointerException if the coin type is null
     */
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

    /**
     * Plays the Shield collision-protection sound.
     *
     * <p>The sound is requested only while the gameplay
     * session is neither finished nor disposed.</p>
     */
    public void onShieldHit() {

        if (!finished && !disposed) {

            playSafely(SoundEffect.SHIELD_HIT);
        }
    }

    // =====================================================
    // High score achievement
    // =====================================================

    /**
     * Processes a change to the current gameplay score.
     *
     * <p>The new high score sound is requested when the
     * current score strictly exceeds the saved high score.</p>
     *
     * <p>The achievement is announced at most once per
     * gameplay attempt. No achievement sound is requested
     * when the saved high score is unavailable.</p>
     *
     * <p>Notifications are ignored after completion or
     * disposal. Score validation still occurs before
     * checking these lifecycle conditions.</p>
     *
     * @param score the current non-negative gameplay score
     * @throws IllegalArgumentException if the score is negative
     */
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

    /**
     * Restores the achievement baseline for loaded gameplay.
     *
     * <p>If the restored score already exceeds the saved
     * high score, the achievement is marked as announced
     * without playing its sound again.</p>
     *
     * <p>This prevents previously achieved records from
     * producing duplicate audio notifications when
     * gameplay is restored from persistent storage.</p>
     *
     * <p>This operation is permitted only before gameplay
     * completion or session disposal.</p>
     *
     * @param restoredScore the restored non-negative gameplay score
     * @throws IllegalArgumentException if the restored score is negative
     * @throws IllegalStateException if the session is finished or disposed
     */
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

    /**
     * Provides audio feedback for gameplay completion.
     *
     * <p>Marks the gameplay attempt as finished before
     * stopping gameplay music and requesting the
     * appropriate outcome sound.</p>
     *
     * <p>Victory produces the victory sound, while an
     * unsuccessful outcome produces the game-over sound.</p>
     *
     * <p>Repeated completion notifications and notifications
     * after disposal are ignored.</p>
     *
     * @param victory whether gameplay ended successfully
     */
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

    /**
     * Resets session-specific audio notification state.
     *
     * <p>Updates the saved high score reference and clears
     * the achievement and completion notification flags.</p>
     *
     * <p>Active sound effects are stopped so that audio
     * from the previous attempt does not continue playing.</p>
     *
     * <p>Reset requests are ignored after session disposal.</p>
     *
     * @param newHighScore the saved high score for the new attempt,
     *                     or an empty optional when unavailable
     * @throws NullPointerException if the optional is null
     *         and the listener has not been disposed
     * @throws IllegalArgumentException if the supplied high score
     *         is negative and the listener has not been disposed
     */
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

    /**
     * Disposes the gameplay audio listener.
     *
     * <p>Marks the listener as permanently disposed,
     * stops gameplay music and stops active sound effects.</p>
     *
     * <p>Repeated disposal requests have no additional effect.
     * The application-wide audio manager remains available
     * for subsequent gameplay sessions and menu audio.</p>
     */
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

    /**
     * Requests a sound effect with guarded failure handling.
     *
     * <p>Runtime and linkage failures are logged rather
     * than propagated to the gameplay caller.</p>
     *
     * @param effect the sound effect to play
     */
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

    /**
     * Safely stops background music associated with gameplay.
     *
     * <p>Checks the selected track before stopping music
     * to avoid interrupting main-menu background music.</p>
     *
     * <p>Runtime and linkage failures are logged.</p>
     */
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

    /**
     * Safely stops active sound effects.
     *
     * <p>Runtime and linkage failures during cleanup
     * are logged rather than propagated.</p>
     */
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

    /**
     * Validates an optional saved high score.
     *
     * <p>An empty optional represents an unavailable
     * saved high score. Present scores must be non-negative.</p>
     *
     * @param highScore the optional saved high score to validate
     * @return the supplied optional after successful validation
     * @throws NullPointerException if the optional is null
     * @throws IllegalArgumentException if the contained score is negative
     */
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