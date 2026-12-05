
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
 * All playback operations must be performed on the
 * JavaFX application thread.
 */
public final class JavaFxAudioService implements AudioService {

    private static final Logger LOGGER =
            GameLogger.getLogger(JavaFxAudioService.class);

    // Cache short sound effects instead of repeatedly
    // loading them from the resource directory.

    private final Map<SoundEffect, AudioClip> effectCache =
            new EnumMap<>(SoundEffect.class);

    // Prevent repeated attempts to load unavailable audio.

    private final Set<SoundEffect> unavailableEffects =
            EnumSet.noneOf(SoundEffect.class);

    private final Set<MusicTrack> unavailableTracks =
            EnumSet.noneOf(MusicTrack.class);

    private final Function<String, URL> resourceResolver;

    // Only one background music player may be active.

    private MediaPlayer musicPlayer;

    private MusicTrack currentTrack;

    private boolean closed;

    // =====================================================
    // Constructors
    // =====================================================

    public JavaFxAudioService() {

        this(JavaFxAudioService.class::getResource);
    }

    // Package-private constructor for deterministic testing.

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

    @Override
    public void stopEffects() {

        for (AudioClip clip : effectCache.values()) {

            stopClip(clip);
        }
    }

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
