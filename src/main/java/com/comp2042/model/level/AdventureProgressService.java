package com.comp2042.model.level;

import com.comp2042.persistence.AdventureProgressRepository;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * F11 - Coordinates Adventure progression and persistence.
 *
 * Existing LevelProgression rules remain responsible
 * for unlocking levels and validating completion.
 */
public final class AdventureProgressService {

    private final AdventureProgressRepository repository;

    private final LevelProgression progression =
            new LevelProgression();

    private int persistedCompletedLevel;

    private IOException loadFailure;

    public AdventureProgressService(
            AdventureProgressRepository repository) {

        this.repository =
                Objects.requireNonNull(repository);

        restoreProgress();
    }

    // =====================================================
    // Restore progression on startup
    // =====================================================

    private void restoreProgress() {

        try {

            int highestCompletedLevel =
                    repository.load();

            validateProgress(highestCompletedLevel);

            // Replay completed levels sequentially
            // using the existing progression rules.

            for (int level = 1;
                 level <= highestCompletedLevel;
                 level++) {

                progression.completeLevel(level);
            }

            persistedCompletedLevel =
                    highestCompletedLevel;

        } catch (IOException exception) {

            loadFailure = exception;

        } catch (SecurityException exception) {

            loadFailure = new IOException(
                    "Unable to access Adventure progression",
                    exception
            );

        } catch (IllegalArgumentException exception) {

            loadFailure = new IOException(
                    "Invalid Adventure progression",
                    exception
            );
        }
    }

    private static void validateProgress(int level) {

        if (level < 0
                || level > LevelRepository.getLevelCount()) {

            throw new IllegalArgumentException(
                    "Invalid highest completed level"
            );
        }
    }

    // =====================================================
    // Progression access
    // =====================================================

    public LevelProgression getProgression() {

        return progression;
    }

    public Optional<IOException> getLoadFailure() {

        return Optional.ofNullable(loadFailure);
    }

    public boolean isPersistenceAvailable() {

        return loadFailure == null;
    }

    public boolean hasUnsavedProgress() {

        return progression.getHighestCompletedLevel()
                > persistedCompletedLevel;
    }

    // =====================================================
    // Complete an Adventure level
    // =====================================================

    public boolean completeLevel(int levelNumber)
            throws IOException {

        // Preserve the existing validation and
        // unlocking behaviour.

        boolean newlyCompleted =
                progression.completeLevel(levelNumber);

        // Replaying an already completed level does
        // not require a write unless a previous save failed.

        savePendingProgress();

        return newlyCompleted;
    }

    // =====================================================
    // Persist completed levels
    // =====================================================

    public void savePendingProgress()
            throws IOException {

        if (!hasUnsavedProgress()) {

            return;
        }

        if (loadFailure != null) {

            // Never automatically overwrite an existing
            // progress file that could not be loaded.

            throw new IOException(
                    "Adventure progress cannot be saved "
                            + "because the original file "
                            + "could not be loaded",
                    loadFailure
            );
        }

        int highestCompletedLevel =
                progression.getHighestCompletedLevel();

        try {

            repository.save(highestCompletedLevel);

            persistedCompletedLevel =
                    highestCompletedLevel;

        } catch (SecurityException exception) {

            throw new IOException(
                    "Unable to save Adventure progression",
                    exception
            );
        }
    }
}