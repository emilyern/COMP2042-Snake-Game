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
 */
public final class ApplicationAudio implements AutoCloseable {

    private static final Logger LOGGER =
            GameLogger.getLogger(ApplicationAudio.class);

    private final AudioSettingsRepository repository;

    private final AudioManager manager;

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

    public AudioManager getManager() {

        return manager;
    }

    public AudioSettings getSettings() {

        return manager.getSettings();
    }

    // =====================================================
    // Persistent settings
    // =====================================================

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

    public void showMenu() {

        runSafely(manager::playMenuMusic);
    }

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
     * Gameplay music begins only after the player resumes.
     */
    public void showLoadedGameplayPaused() {

        runSafely(manager::stopMusic);

        runSafely(manager::stopEffects);
    }

    // =====================================================
    // Gameplay lifecycle events
    // =====================================================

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

    private boolean isGameplayTrackSelected() {

        return manager.getCurrentTrack()
                .filter(track ->
                        track == MusicTrack.GAMEPLAY
                )
                .isPresent();
    }

    private void stopGameplayMusic() {

        if (isGameplayTrackSelected()) {

            manager.stopMusic();
        }
    }

    // =====================================================
    // Audio failure isolation
    // =====================================================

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