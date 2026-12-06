package com.comp2042.audio;

import com.comp2042.event.GameEventType;
import com.comp2042.persistence.AudioSettingsRepository;
import com.comp2042.util.GameLogger;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F10 / F11 - Application-wide audio lifecycle management.
 *
 * <p>Coordinates background music, menu sound effects,
 * persistent audio preferences and gameplay lifecycle events.</p>
 *
 * <p>Playback operations are delegated to {@link AudioManager},
 * while persistent audio settings are managed through
 * {@link AudioSettingsRepository}.</p>
 *
 * <p>Audio failures are isolated from ordinary application
 * navigation and gameplay lifecycle operations.</p>
 *
 * <p>Restored gameplay initially remains silent until
 * the player resumes the saved session.</p>
 *
 * @see AudioManager
 * @see AudioSettings
 * @see AudioSettingsRepository
 * @see GameEventType
 */
public final class ApplicationAudio implements AutoCloseable {

    /** Logger used to report application audio failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(ApplicationAudio.class);

    /** Injected repository responsible for persistent audio preferences. */
    private final AudioSettingsRepository repository;

    /** Manager coordinating application-wide audio playback. */
    private final AudioManager manager;

    /**
     * Creates the application-wide audio coordinator.
     *
     * <p>Loads previously saved audio preferences before
     * constructing the audio manager.</p>
     *
     * <p>Both playback and persistence dependencies are
     * injected, allowing independent testing without
     * JavaFX media playback or actual user files.</p>
     *
     * @param service the underlying audio playback service
     * @param repository the repository storing audio preferences
     * @throws NullPointerException if either dependency is null
     */
    public ApplicationAudio(
            AudioService service,
            AudioSettingsRepository repository) {

        Objects.requireNonNull(service);

        this.repository =
                Objects.requireNonNull(repository);

        manager = new AudioManager(
                service,
                loadSettings()
        );
    }

    /**
     * Loads audio preferences from persistent storage.
     *
     * <p>Input/output and security failures are logged.
     * Default preferences are returned when loading fails,
     * allowing the application to continue operating.</p>
     *
     * <p>This fallback does not overwrite the existing
     * settings file.</p>
     *
     * @return the loaded settings, or default settings
     *         when a supported storage failure occurs
     */
    private AudioSettings loadSettings() {

        try {

            return repository.load();

        } catch (IOException
                 | SecurityException exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to load audio settings. "
                            + "Using default settings.",
                    exception
            );

            return AudioSettings.defaults();
        }
    }

    /**
     * Returns the application-wide audio manager.
     *
     * @return the shared audio manager
     */
    public AudioManager getManager() {

        return manager;
    }

    /**
     * Returns the current immutable audio preferences.
     *
     * @return the settings currently held by the audio manager
     */
    public AudioSettings getSettings() {

        return manager.getSettings();
    }

    // =====================================================
    // Persistent settings
    // =====================================================

    /**
     * Persists and applies updated audio preferences.
     *
     * <p>Preferences are saved through the repository before
     * being applied to the audio manager.</p>
     *
     * <p>If persistence fails, the manager retains its
     * previous audio preferences.</p>
     *
     * <p>Saving is not permitted after the audio manager
     * has been closed.</p>
     *
     * @param settings the replacement audio preferences
     * @throws NullPointerException if the settings are null
     * @throws IllegalStateException if application audio is closed
     * @throws IOException if the preferences cannot be persisted
     */
    public void saveSettings(
            AudioSettings settings) throws IOException {

        Objects.requireNonNull(settings);

        if (manager.isClosed()) {

            throw new IllegalStateException(
                    "Application audio is closed"
            );
        }

        repository.save(settings);

        manager.applySettings(settings);
    }

    // =====================================================
    // Menu audio
    // =====================================================

    /**
     * Requests background music for the main menu.
     *
     * <p>Repeated requests for the same track do not
     * unnecessarily restart playback.</p>
     */
    public void showMenu() {

        runSafely(manager::playMenuMusic);
    }

    /**
     * Requests the menu interaction sound effect.
     *
     * <p>Playback respects the current sound effect
     * enablement and volume preferences.</p>
     */
    public void playMenuClick() {

        runSafely(
                () -> manager.playEffect(
                        SoundEffect.MENU_CLICK
                )
        );
    }

    // =====================================================
    // Gameplay music
    // =====================================================

    /**
     * Requests background music for active gameplay.
     *
     * <p>Selects the gameplay track and resumes playback
     * if the selected track is logically paused.</p>
     *
     * <p>Actual playback remains subject to the current
     * audio preferences.</p>
     */
    public void showGameplay() {

        runSafely(() -> {

            manager.playGameplayMusic();

            manager.resumeMusic();
        });
    }

    // =====================================================
    // F11 - Loaded gameplay starts silently
    // =====================================================

    /**
     * Called when a saved game has been successfully
     * restored in the paused state.
     *
     * <p>Gameplay music begins only after the player resumes.</p>
     *
     * <p>Previously selected music and active sound effects
     * are stopped through separate guarded operations.</p>
     */
    public void showLoadedGameplayPaused() {

        runSafely(manager::stopMusic);

        runSafely(manager::stopEffects);
    }

    // =====================================================
    // Gameplay lifecycle events
    // =====================================================

    /**
     * Processes gameplay lifecycle events affecting background music.
     *
     * <p>Starting or resuming gameplay requests gameplay music.
     * Pausing gameplay pauses the currently selected gameplay track.</p>
     *
     * <p>Restarting gameplay stops and reselects gameplay music.
     * Game completion and disposal stop gameplay music.</p>
     *
     * <p>Events unrelated to the audio lifecycle are ignored.
     * Menu music is not stopped by gameplay-specific cleanup.</p>
     *
     * @param type the gameplay event type
     * @throws NullPointerException if the event type is null
     */
    public void onGameplayEvent(GameEventType type) {

        Objects.requireNonNull(type);

        switch (type) {

            case GAME_STARTED, GAME_RESUMED ->
                    showGameplay();

            case GAME_PAUSED ->
                    runSafely(() -> {

                        if (isGameplayTrackSelected()) {

                            manager.pauseMusic();
                        }
                    });

            case GAME_RESET ->
                    runSafely(() -> {

                        stopGameplayMusic();

                        showGameplay();
                    });

            case GAME_OVER, GAME_WON, GAME_DISPOSED ->
                    runSafely(this::stopGameplayMusic);

            default -> {
                // Other events do not change music.
            }
        }
    }

    /**
     * Determines whether gameplay music is currently selected.
     *
     * <p>Checks track selection rather than whether the
     * underlying music is currently audible.</p>
     *
     * @return {@code true} if the selected track is gameplay music
     */
    private boolean isGameplayTrackSelected() {

        return manager.getCurrentTrack()
                .filter(track ->
                        track == MusicTrack.GAMEPLAY
                )
                .isPresent();
    }

    /**
     * Stops music only when the gameplay track is selected.
     *
     * <p>Prevents gameplay cleanup from unintentionally
     * stopping main-menu background music.</p>
     */
    private void stopGameplayMusic() {

        if (isGameplayTrackSelected()) {

            manager.stopMusic();
        }
    }

    // =====================================================
    // Audio failure isolation
    // =====================================================

    /**
     * Executes an audio operation with guarded failure handling.
     *
     * <p>Operations are ignored after the audio manager
     * has been closed.</p>
     *
     * <p>Runtime and linkage failures are logged rather
     * than propagated, preventing supported audio failures
     * from interrupting ordinary application operations.</p>
     *
     * @param operation the audio operation to execute
     */
    private void runSafely(Runnable operation) {

        if (manager.isClosed()) {

            return;
        }

        try {

            operation.run();

        } catch (RuntimeException | LinkageError exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Application audio operation failed",
                    exception
            );
        }
    }

    /**
     * Closes the application-wide audio manager.
     *
     * <p>Resource cleanup is delegated to the manager.
     * Runtime and linkage failures during cleanup are
     * logged instead of being propagated.</p>
     */
    @Override
    public void close() {

        try {

            manager.close();

        } catch (RuntimeException | LinkageError exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to release application audio",
                    exception
            );
        }
    }
}