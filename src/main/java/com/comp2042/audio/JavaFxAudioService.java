package com.comp2042.audio;

import com.comp2042.util.GameLogger;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import java.net.URL;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F10 - JavaFX implementation of the audio playback service.
 *
 * <p>Uses {@link AudioClip} for short sound effects and
 * {@link MediaPlayer} for continuously looping background music.</p>
 *
 * <p>Sound effects are cached to avoid repeatedly loading
 * the same audio resources. Only one background music player
 * is maintained at a time.</p>
 *
 * <p>Unavailable audio resources are recorded to prevent
 * repeated playback attempts. Playback and resource failures
 * are logged so that supported failure conditions do not
 * unnecessarily interrupt gameplay.</p>
 *
 * <p>Obsolete asynchronous media error callbacks are ignored
 * to prevent an earlier music player from interfering with
 * the currently active player.</p>
 *
 * <p>All playback operations must be performed on the
 * JavaFX Application Thread.</p>
 *
 * @see AudioService
 * @see AudioManager
 * @see SoundEffect
 * @see MusicTrack
 */
public final class JavaFxAudioService implements AudioService {

    /** Logger used to report audio playback and resource failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(JavaFxAudioService.class);

    // Cache short sound effects instead of repeatedly
    // loading them from the resource directory.

    /** Cached audio clips indexed by their sound effect types. */
    private final Map<SoundEffect, AudioClip> effectCache =
            new EnumMap<>(SoundEffect.class);

    // Prevent repeated attempts to load unavailable audio.

    /** Sound effects that failed to load or play. */
    private final Set<SoundEffect> unavailableEffects =
            EnumSet.noneOf(SoundEffect.class);

    /** Background music tracks that failed to load or play. */
    private final Set<MusicTrack> unavailableTracks =
            EnumSet.noneOf(MusicTrack.class);

    /** Operation resolving classpath audio resource locations. */
    private final Function<String, URL> resourceResolver;

    // Only one background music player may be active.

    /** Current background music player, or null when unavailable. */
    private MediaPlayer musicPlayer;

    /** Track associated with the current music player. */
    private MusicTrack currentTrack;

    /** Whether this audio service has been closed. */
    private boolean closed;

    // =====================================================
    // Constructors
    // =====================================================

    /**
     * Creates an audio service using the standard
     * classpath resource resolver.
     */
    public JavaFxAudioService() {

        this(JavaFxAudioService.class::getResource);
    }

    // Package-private constructor for deterministic testing.

    /**
     * Creates an audio service with an injected resource resolver.
     *
     * <p>Resource resolution can be controlled independently
     * during testing, including missing-resource scenarios.</p>
     *
     * @param resourceResolver the operation resolving audio paths
     * @throws NullPointerException if the resource resolver is null
     */
    JavaFxAudioService(
            Function<String, URL> resourceResolver) {

        this.resourceResolver =
                Objects.requireNonNull(
                        resourceResolver
                );
    }

    // =====================================================
    // Sound effects
    // =====================================================

    /**
     * Plays the requested sound effect at the supplied volume.
     *
     * <p>Cached clips are reused. A previously playing copy
     * of the same effect is stopped before playback starts
     * again, preventing overlapping copies of that effect.</p>
     *
     * <p>Playback is ignored when the service is closed,
     * the requested volume is zero or the effect has
     * previously failed to load or play.</p>
     *
     * <p>Runtime and linkage failures remove the affected
     * clip from the cache and mark the effect unavailable.</p>
     *
     * @param effect the requested sound effect
     * @param volume the normalised playback volume
     * @throws NullPointerException if the effect is null
     * @throws IllegalArgumentException if the volume is invalid
     */
    @Override
    public void playEffect(
            SoundEffect effect,
            double volume) {

        Objects.requireNonNull(effect);

        validateVolume(volume);

        if (closed
                || volume == 0.0
                || unavailableEffects.contains(effect)) {

            return;
        }

        try {

            AudioClip clip =
                    effectCache.computeIfAbsent(
                            effect,
                            this::loadEffect
                    );

            // Prevent overlapping copies of the same effect.

            if (clip.isPlaying()) {

                clip.stop();
            }

            clip.play(volume);

        } catch (RuntimeException | LinkageError exception) {

            AudioClip failedClip =
                    effectCache.remove(effect);

            unavailableEffects.add(effect);

            if (failedClip != null) {

                stopClip(failedClip);
            }

            logFailure(
                    "Unable to play sound effect: " + effect,
                    exception
            );
        }
    }

    /**
     * Loads an audio clip from its configured resource.
     *
     * <p>The clip is configured to play once rather than
     * repeating continuously.</p>
     *
     * @param effect the sound effect to load
     * @return the newly created audio clip
     * @throws IllegalArgumentException if the resource is missing
     */
    private AudioClip loadEffect(
            SoundEffect effect) {

        URL resource = requireResource(
                effect.getResourcePath()
        );

        AudioClip clip =
                new AudioClip(
                        resource.toExternalForm()
                );

        clip.setCycleCount(1);

        return clip;
    }

    // =====================================================
    // Background music
    // =====================================================

    /**
     * Starts or resumes continuously looping background music.
     *
     * <p>When the requested track is already loaded, the
     * existing player is reused and its volume is updated.</p>
     *
     * <p>Requesting a different track stops and disposes the
     * previous player before constructing its replacement.
     * Previously unavailable tracks are not loaded again.</p>
     *
     * <p>Both immediate and asynchronous media failures
     * are handled through logging and player cleanup.</p>
     *
     * <p>A closed service ignores playback requests after
     * argument validation.</p>
     *
     * @param track the background music track to play
     * @param volume the normalised playback volume
     * @throws NullPointerException if the track is null
     * @throws IllegalArgumentException if the volume is invalid
     */
    @Override
    public void playMusic(
            MusicTrack track,
            double volume) {

        Objects.requireNonNull(track);

        validateVolume(volume);

        if (closed) {

            return;
        }

        // Reuse the existing player if the requested
        // background music track is already loaded.

        if (currentTrack == track
                && musicPlayer != null) {

            try {

                musicPlayer.setVolume(volume);

                musicPlayer.play();

            } catch (RuntimeException
                     | LinkageError exception) {

                handleMusicFailure(
                        musicPlayer,
                        track,
                        exception
                );
            }

            return;
        }

        // Release the previous track before starting
        // another track to prevent overlapping music.

        stopMusic();

        if (unavailableTracks.contains(track)) {

            return;
        }

        try {

            URL resource =
                    requireResource(
                            track.getResourcePath()
                    );

            Media media =
                    new Media(
                            resource.toExternalForm()
                    );

            MediaPlayer player =
                    new MediaPlayer(media);

            musicPlayer = player;

            currentTrack = track;

            player.setCycleCount(
                    MediaPlayer.INDEFINITE
            );

            player.setVolume(volume);

            // Handle asynchronous JavaFX media failures.

            media.setOnError(
                    () -> handleMusicFailure(
                            player,
                            track,
                            media.getError()
                    )
            );

            player.setOnError(
                    () -> handleMusicFailure(
                            player,
                            track,
                            player.getError()
                    )
            );

            // Handle errors that may already have occurred
            // before the error handlers were registered.

            if (media.getError() != null) {

                handleMusicFailure(
                        player,
                        track,
                        media.getError()
                );

                return;
            }

            if (player.getError() != null) {

                handleMusicFailure(
                        player,
                        track,
                        player.getError()
                );

                return;
            }

            player.play();

        } catch (RuntimeException | LinkageError exception) {

            unavailableTracks.add(track);

            logFailure(
                    "Unable to play background music: " + track,
                    exception
            );

            stopMusic();
        }
    }

    // =====================================================
    // Background music lifecycle
    // =====================================================

    /**
     * Pauses the current background music player.
     *
     * <p>The player is retained so that playback can
     * subsequently resume from its paused position.</p>
     *
     * <p>No action is performed when the service is closed
     * or no music player exists.</p>
     */
    @Override
    public void pauseMusic() {

        if (closed || musicPlayer == null) {

            return;
        }

        try {

            musicPlayer.pause();

        } catch (RuntimeException | LinkageError exception) {

            handleMusicFailure(
                    musicPlayer,
                    currentTrack,
                    exception
            );
        }
    }

    /**
     * Resumes playback using the current background music player.
     *
     * <p>No new player is created. The operation is ignored
     * when the service is closed or no player exists.</p>
     */
    @Override
    public void resumeMusic() {

        if (closed || musicPlayer == null) {

            return;
        }

        try {

            musicPlayer.play();

        } catch (RuntimeException | LinkageError exception) {

            handleMusicFailure(
                    musicPlayer,
                    currentTrack,
                    exception
            );
        }
    }

    /**
     * Stops and disposes the current background music player.
     *
     * <p>Clears the active player and track references before
     * stopping playback so that obsolete asynchronous error
     * callbacks cannot affect a replacement player.</p>
     *
     * <p>Player disposal is attempted in a finally block,
     * including when stopping playback fails.</p>
     *
     * <p>Repeated calls have no effect when no player exists.</p>
     */
    @Override
    public void stopMusic() {

        MediaPlayer previousPlayer =
                musicPlayer;

        // Clear the references before disposing the player.
        // Ignore callbacks from players no longer in use.

        musicPlayer = null;

        currentTrack = null;

        if (previousPlayer == null) {

            return;
        }

        try {

            previousPlayer.stop();

        } catch (RuntimeException | LinkageError exception) {

            logFailure(
                    "Unable to stop background music",
                    exception
            );

        } finally {

            disposePlayer(previousPlayer);
        }
    }

    /**
     * Adjusts the current background music volume.
     *
     * <p>Updates the existing music player without creating
     * a replacement or restarting the track.</p>
     *
     * <p>The volume is validated even when the service is
     * closed or no music player exists.</p>
     *
     * @param volume the new normalised music volume
     * @throws IllegalArgumentException if the volume is invalid
     */
    @Override
    public void setMusicVolume(double volume) {

        validateVolume(volume);

        if (closed || musicPlayer == null) {

            return;
        }

        try {

            musicPlayer.setVolume(volume);

        } catch (RuntimeException | LinkageError exception) {

            handleMusicFailure(
                    musicPlayer,
                    currentTrack,
                    exception
            );
        }
    }

    // =====================================================
    // Sound effect lifecycle
    // =====================================================

    /**
     * Stops playback of all cached sound effects.
     *
     * <p>The clips remain cached for subsequent playback.
     * Individual stopping failures are handled separately.</p>
     */
    @Override
    public void stopEffects() {

        for (AudioClip clip : effectCache.values()) {

            stopClip(clip);
        }
    }

    /**
     * Attempts to stop playback of an individual audio clip.
     *
     * <p>Runtime and linkage failures are logged rather
     * than propagated to the caller.</p>
     *
     * @param clip the audio clip to stop
     */
    private void stopClip(AudioClip clip) {

        try {

            clip.stop();

        } catch (RuntimeException | LinkageError exception) {

            logFailure(
                    "Unable to stop sound effect",
                    exception
            );
        }
    }

    // =====================================================
    // Audio resource disposal
    // =====================================================

    /**
     * Closes the audio service and releases playback resources.
     *
     * <p>Stops and disposes the background music player,
     * stops cached sound effects and clears cached resource
     * references and unavailable-resource records.</p>
     *
     * <p>The service cannot be reopened after closure.
     * Repeated closure requests have no additional effect.</p>
     */
    @Override
    public void close() {

        if (closed) {

            return;
        }

        closed = true;

        stopMusic();

        stopEffects();

        effectCache.clear();

        unavailableEffects.clear();

        unavailableTracks.clear();
    }

    /**
     * Attempts to release the resources owned by a music player.
     *
     * <p>Runtime and linkage failures during disposal
     * are logged rather than propagated.</p>
     *
     * @param player the background music player to dispose
     */
    private void disposePlayer(
            MediaPlayer player) {

        try {

            player.dispose();

        } catch (RuntimeException | LinkageError exception) {

            logFailure(
                    "Unable to dispose music player",
                    exception
            );
        }
    }

    // =====================================================
    // Error handling
    // =====================================================

    /**
     * Handles a background music playback failure.
     *
     * <p>Only failures associated with the currently active
     * music player are processed. Errors originating from
     * previous or already disposed players are ignored.</p>
     *
     * <p>The affected track is marked unavailable when known,
     * the failure is logged and the active player is stopped
     * and disposed.</p>
     *
     * @param player the player associated with the failure
     * @param track the affected music track, or null when unknown
     * @param exception the underlying playback failure
     */
    private void handleMusicFailure(
            MediaPlayer player,
            MusicTrack track,
            Throwable exception) {

        // An old player's asynchronous error must not
        // interfere with the currently active player.

        if (player == null
                || player != musicPlayer) {

            return;
        }

        if (track != null) {

            unavailableTracks.add(track);
        }

        logFailure(
                "Background music playback failed: " + track,
                exception
        );

        stopMusic();
    }

    /**
     * Resolves a required audio resource through the
     * configured resource resolver.
     *
     * @param resourcePath the classpath location of the audio file
     * @return the resolved resource URL
     * @throws IllegalArgumentException if the resolver returns null
     */
    private URL requireResource(
            String resourcePath) {

        URL resource =
                resourceResolver.apply(
                        resourcePath
                );

        if (resource == null) {

            throw new IllegalArgumentException(
                    "Missing audio resource: "
                            + resourcePath
            );
        }

        return resource;
    }

    /**
     * Validates a requested audio playback volume.
     *
     * <p>Rejects non-finite values and values outside
     * the supported range defined by {@link AudioSettings}.</p>
     *
     * @param volume the normalised audio volume to validate
     * @throws IllegalArgumentException if the volume is invalid
     */
    private static void validateVolume(
            double volume) {

        if (!Double.isFinite(volume)
                || volume < AudioSettings.MIN_VOLUME
                || volume > AudioSettings.MAX_VOLUME) {

            throw new IllegalArgumentException(
                    "Audio volume must be between 0.0 and 1.0"
            );
        }
    }

    /**
     * Records an audio-related failure at warning level.
     *
     * @param message the descriptive failure message
     * @param exception the underlying failure
     */
    private static void logFailure(
            String message,
            Throwable exception) {

        LOGGER.log(
                Level.WARNING,
                message,
                exception
        );
    }
}