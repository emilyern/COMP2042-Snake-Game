package com.comp2042.model.level;

import com.comp2042.persistence.AdventureProgressRepository;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * Coordinates Adventure level progression and persistent storage.
 *
 * <p>This service connects the existing {@link LevelProgression}
 * model with an {@link AdventureProgressRepository}, allowing
 * completed levels and unlocked levels to remain available
 * after the application is closed and reopened.</p>
 *
 * <p>Level validation and unlocking rules remain the
 * responsibility of {@link LevelProgression}, while the
 * repository is responsible for loading and saving progress.</p>
 *
 * <p>If saving fails, completed levels remain available in
 * memory and pending progress can be saved again. If the
 * original progress cannot be loaded, subsequent writes
 * are prevented to avoid overwriting potentially recoverable
 * saved data.</p>
 *
 * @see LevelProgression
 * @see LevelRepository
 * @see AdventureProgressRepository
 */
public final class AdventureProgressService {

    /** Repository responsible for loading and saving progress. */
    private final AdventureProgressRepository repository;

    /** Current Adventure progression maintained in memory. */
    private final LevelProgression progression =
            new LevelProgression();

    /** Highest completed level successfully loaded or saved. */
    private int persistedCompletedLevel;

    /** Failure encountered while loading the original progress. */
    private IOException loadFailure;

    /**
     * Creates an Adventure progression service and attempts
     * to restore previously saved progress.
     *
     * <p>The repository is supplied through dependency
     * injection, allowing different persistence implementations
     * to be used without modifying progression logic.</p>
     *
     * <p>Loading failures are recorded internally rather than
     * propagated from the constructor. This allows the
     * application to continue using its in-memory progression.</p>
     *
     * @param repository the repository used to load and save
     *                   Adventure progress
     * @throws NullPointerException if the repository is null
     */
    public AdventureProgressService(
            AdventureProgressRepository repository) {

        this.repository =
                Objects.requireNonNull(repository);

        restoreProgress();
    }

    // =====================================================
    // Restore progression on startup
    // =====================================================

    /**
     * Restores the previously saved Adventure progression.
     *
     * <p>The highest completed level is loaded from the
     * repository and validated against the number of
     * available Adventure levels.</p>
     *
     * <p>Completed levels are replayed sequentially through
     * the existing progression model, preserving its
     * validation and unlocking rules.</p>
     *
     * <p>If loading fails because of an input/output error,
     * restricted access or invalid progression data, the
     * failure is recorded in {@link #loadFailure}.</p>
     */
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

    /**
     * Validates the highest completed Adventure level.
     *
     * <p>A value of zero represents a new player who has
     * not completed any levels. Positive values must not
     * exceed the total number of configured levels.</p>
     *
     * @param level the highest completed level to validate
     * @throws IllegalArgumentException if the level is negative
     *         or exceeds the available Adventure level count
     */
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

    /**
     * Returns the current in-memory Adventure progression.
     *
     * <p>The returned object provides access to completed
     * levels, unlocked levels and overall Adventure
     * completion status.</p>
     *
     * <p>The returned object is the live progression model,
     * not a defensive copy. Callers should use
     * {@link #completeLevel(int)} when recording completion
     * that also needs to be persisted.</p>
     *
     * @return the current Adventure progression model
     */
    public LevelProgression getProgression() {

        return progression;
    }

    /**
     * Returns the failure encountered while loading
     * previously saved Adventure progress.
     *
     * <p>An empty optional indicates that no loading
     * failure was recorded.</p>
     *
     * @return an optional containing the loading failure,
     *         or an empty optional if loading succeeded
     */
    public Optional<IOException> getLoadFailure() {

        return Optional.ofNullable(loadFailure);
    }

    /**
     * Determines whether the original progress was
     * loaded without a recorded failure.
     *
     * <p>This method indicates whether persistence is
     * permitted based on the initial loading result.
     * It does not guarantee that future write operations
     * will succeed.</p>
     *
     * @return {@code true} if no loading failure was recorded;
     *         otherwise {@code false}
     */
    public boolean isPersistenceAvailable() {

        return loadFailure == null;
    }

    /**
     * Determines whether the current in-memory progression
     * contains completed levels that have not been persisted.
     *
     * <p>Unsaved progress may exist when a level has been
     * completed successfully in memory but the subsequent
     * repository write has failed.</p>
     *
     * @return {@code true} if the current highest completed
     *         level exceeds the successfully persisted level;
     *         otherwise {@code false}
     */
    public boolean hasUnsavedProgress() {

        return progression.getHighestCompletedLevel()
                > persistedCompletedLevel;
    }

    // =====================================================
    // Complete an Adventure level
    // =====================================================

    /**
     * Records completion of an Adventure level and attempts
     * to persist any pending progress.
     *
     * <p>Completion and unlocking validation are delegated
     * to {@link LevelProgression#completeLevel(int)}.</p>
     *
     * <p>Replaying an already completed level does not
     * normally require another persistence operation.
     * However, any progress remaining unsaved from a
     * previous failure is retried.</p>
     *
     * <p>If persistence fails, the in-memory completion
     * remains recorded. Pending progress can subsequently
     * be saved using {@link #savePendingProgress()}.</p>
     *
     * @param levelNumber the Adventure level being completed
     * @return {@code true} if the level was newly completed;
     *         {@code false} if it had already been completed
     * @throws IllegalArgumentException if the level number
     *         is outside the supported Adventure level range
     * @throws IllegalStateException if the level is locked
     * @throws IOException if pending progression cannot be saved
     */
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

    /**
     * Persists Adventure progression that has not yet
     * been successfully saved.
     *
     * <p>If no unsaved progress exists, this method returns
     * without accessing the repository.</p>
     *
     * <p>Saving is prevented when the original progress
     * could not be loaded. This protects existing saved
     * data from being automatically overwritten after
     * a loading failure.</p>
     *
     * <p>The persisted completion marker is updated only
     * after the repository successfully saves the current
     * highest completed level. If saving fails, progress
     * remains pending and may be retried later.</p>
     *
     * @throws IOException if the original progress could
     *         not be loaded, the repository write fails,
     *         or access to persistent storage is restricted
     */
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