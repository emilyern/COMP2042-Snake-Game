package com.comp2042.persistence;

import com.comp2042.model.GameMode;
import com.comp2042.model.save.SavedGame;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;

import java.nio.charset.StandardCharsets;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;

import java.util.Objects;
import java.util.Optional;
import java.util.Properties;
import java.util.UUID;

/**
 * F11 - File-based saved game persistence.
 *
 * <p>Maintains independent save files for Adventure and
 * Endless Mode using UTF-8 properties files.</p>
 *
 * <p>Encoding and decoding are delegated to {@link SaveGameCodec},
 * while completed-session tracking is delegated to
 * {@link CompletedSessionStore}.</p>
 *
 * <p>File-size limits prevent excessively large saved games
 * from being accepted. Temporary-file replacement reduces
 * the risk of damaging existing saves during writing.</p>
 *
 * <p>Storage operations are synchronised on the individual
 * repository instance. This does not provide a transaction
 * across independent repository instances or processes.</p>
 *
 * @see SaveGameRepository
 * @see SavedGame
 * @see com.comp2042.model.save.SaveGameService
 */
public final class FileSaveGameRepository
        implements SaveGameRepository {

    /** Application storage directory within the user's home directory. */
    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    /** Filename of the Adventure saved-game slot. */
    private static final String ADVENTURE_FILE =
            "adventure-save.properties";

    /** Filename of the Endless saved-game slot. */
    private static final String ENDLESS_FILE =
            "endless-save.properties";

    /** Subdirectory containing completed-session markers. */
    private static final String COMPLETED_DIRECTORY =
            "completed-sessions";

    /** Maximum permitted saved-game file size in bytes (1 MiB). */
    private static final int MAX_FILE_BYTES =
            1_048_576;

    /** Absolute and normalised saved-game storage directory. */
    private final Path directory;

    /** Store responsible for persistent session completion tracking. */
    private final CompletedSessionStore completedSessions;

    /**
     * Creates a repository using the default application directory.
     *
     * <p>Saved gameplay is stored within the user's home directory.</p>
     */
    public FileSaveGameRepository() {

        this(
                Path.of(
                        System.getProperty("user.home"),
                        DIRECTORY_NAME
                )
        );
    }

    /**
     * Creates a repository using a custom storage directory.
     *
     * <p>The directory is normalised and converted into an
     * absolute path. A completed-session store is configured
     * within its own subdirectory.</p>
     *
     * <p>A custom directory allows persistence behaviour to
     * be tested without modifying actual player data.</p>
     *
     * @param directory the directory containing saved gameplay
     * @throws NullPointerException if the directory is null
     */
    public FileSaveGameRepository(Path directory) {

        this.directory =
                Objects.requireNonNull(
                                directory,
                                "Save directory must not be null"
                        )
                        .toAbsolutePath()
                        .normalize();

        completedSessions =
                new CompletedSessionStore(
                        this.directory.resolve(
                                COMPLETED_DIRECTORY
                        )
                );
    }

    /**
     * Returns the configured saved-game storage directory.
     *
     * @return the absolute and normalised directory path
     */
    public Path getDirectory() {

        return directory;
    }

    /**
     * Resolves the save file associated with the supplied game mode.
     *
     * <p>Adventure and Endless gameplay use separate files,
     * allowing each mode to retain its own saved session.</p>
     *
     * @param mode the gameplay mode
     * @return the corresponding saved-game file path
     * @throws NullPointerException if the mode is null
     */
    public Path getFilePath(GameMode mode) {

        Objects.requireNonNull(mode);

        String fileName = switch (mode) {

            case ADVENTURE -> ADVENTURE_FILE;

            case ENDLESS -> ENDLESS_FILE;
        };

        return directory.resolve(fileName);
    }

    // =====================================================
    // Save availability
    // =====================================================

    /**
     * Determines whether a regular save file exists for a game mode.
     *
     * <p>A missing file returns false. An existing path that
     * does not identify a regular file is treated as a storage
     * error rather than an empty save slot.</p>
     *
     * <p>This operation does not decode or validate the
     * contents of the saved game.</p>
     *
     * @param mode the gameplay mode to check
     * @return {@code true} if a regular save file exists
     * @throws NullPointerException if the mode is null
     * @throws IOException if file attributes cannot be read
     *         or the path is not a regular file
     */
    @Override
    public synchronized boolean exists(GameMode mode)
            throws IOException {

        Path file = getFilePath(mode);

        try {

            BasicFileAttributes attributes =
                    Files.readAttributes(
                            file,
                            BasicFileAttributes.class
                    );

            if (!attributes.isRegularFile()) {

                throw new IOException(
                        "Save path is not a regular file: "
                                + file
                );
            }

            return true;

        } catch (NoSuchFileException exception) {

            return false;
        }
    }

    // =====================================================
    // Read saved gameplay
    //
    // The repository reads stored snapshots.
    // SaveGameService determines whether the session
    // is eligible to be resumed.
    // =====================================================

    /**
     * Loads the saved gameplay associated with a game mode.
     *
     * <p>Reads at most one byte beyond the file-size limit
     * to detect oversized files. The contents are decoded
     * as UTF-8 and parsed as Java properties.</p>
     *
     * <p>The saved-game codec reconstructs and validates
     * the snapshot. Its mode must match the requested
     * save slot.</p>
     *
     * <p>Session eligibility is determined separately by
     * the saved-game service.</p>
     *
     * @param mode the gameplay mode whose save is requested
     * @return the loaded saved game, or an empty optional
     *         when the file does not exist
     * @throws NullPointerException if the mode is null
     * @throws IOException if the file cannot be read,
     *         exceeds the size limit or contains invalid data
     */
    @Override
    public synchronized Optional<SavedGame> load(
            GameMode mode) throws IOException {

        Path file = getFilePath(mode);

        byte[] contents;

        try (InputStream input =
                     Files.newInputStream(file)) {

            contents = input.readNBytes(
                    MAX_FILE_BYTES + 1
            );

        } catch (NoSuchFileException exception) {

            return Optional.empty();
        }

        if (contents.length > MAX_FILE_BYTES) {

            throw new IOException(
                    "Saved game file exceeds maximum size"
            );
        }

        Properties properties = new Properties();

        try (Reader reader =
                     new InputStreamReader(
                             new ByteArrayInputStream(contents),
                             StandardCharsets.UTF_8.newDecoder()
                     )) {

            properties.load(reader);

        } catch (IllegalArgumentException exception) {

            throw new IOException(
                    "Invalid save file format: " + file,
                    exception
            );
        }

        SavedGame savedGame =
                SaveGameCodec.decode(properties);

        if (savedGame.mode() != mode) {

            throw new IOException(
                    "Saved game mode does not match its save slot"
            );
        }

        return Optional.of(savedGame);
    }

    // =====================================================
    // Save gameplay
    // =====================================================

    /**
     * Persists the supplied gameplay session in its associated slot.
     *
     * <p>Previously completed sessions are rejected.
     * The snapshot is encoded before creating a temporary
     * file in the storage directory.</p>
     *
     * <p>The encoded file must satisfy the maximum file-size
     * limit before replacing the destination save.
     * Remaining temporary files are deleted in a finally block.</p>
     *
     * <p>This repository operation can replace an existing save.
     * Player overwrite confirmation is handled by higher-level
     * components.</p>
     *
     * @param savedGame the gameplay session to persist
     * @throws NullPointerException if the saved game is null
     * @throws IllegalArgumentException if snapshot validation fails
     * @throws IOException if the session is completed, the file
     *         exceeds the size limit or persistence fails
     */
    @Override
    public synchronized void save(SavedGame savedGame)
            throws IOException {

        Objects.requireNonNull(
                savedGame,
                "Saved game must not be null"
        );

        // F11 - Completed sessions cannot be saved again.

        if (isCompleted(savedGame.sessionId())) {

            throw new IOException(
                    "Completed gameplay cannot be saved again"
            );
        }

        Properties properties =
                SaveGameCodec.encode(savedGame);

        Path destination =
                getFilePath(savedGame.mode());

        Files.createDirectories(directory);

        Path temporaryFile =
                Files.createTempFile(
                        directory,
                        "snake-save-",
                        ".tmp"
                );

        try {

            try (Writer writer =
                         Files.newBufferedWriter(
                                 temporaryFile,
                                 StandardCharsets.UTF_8
                         )) {

                properties.store(
                        writer,
                        "Advanced Snake - Saved Game"
                );
            }

            if (Files.size(temporaryFile)
                    > MAX_FILE_BYTES) {

                throw new IOException(
                        "Encoded save exceeds maximum file size"
                );
            }

            replaceFile(
                    temporaryFile,
                    destination
            );

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    // =====================================================
    // Safe file replacement
    // =====================================================

    /**
     * Replaces a destination save with a fully written temporary file.
     *
     * <p>Atomic movement is attempted first. Ordinary replacement
     * is used when the file system does not support atomic movement.</p>
     *
     * <p>The fallback does not guarantee atomic replacement.</p>
     *
     * @param temporaryFile the fully written temporary file
     * @param destination the destination saved-game file
     * @throws IOException if replacement fails
     */
    private static void replaceFile(
            Path temporaryFile,
            Path destination) throws IOException {

        try {

            Files.move(
                    temporaryFile,
                    destination,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException exception) {

            Files.move(
                    temporaryFile,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    // =====================================================
    // Delete saved gameplay
    // =====================================================

    /**
     * Deletes the saved gameplay associated with a game mode.
     *
     * <p>Only the selected mode's save file is removed.
     * Other saved-game files and completed-session markers
     * remain unchanged.</p>
     *
     * @param mode the gameplay mode whose save is deleted
     * @return {@code true} if a file was deleted;
     *         otherwise {@code false}
     * @throws NullPointerException if the mode is null
     * @throws IOException if availability checking or deletion fails
     */
    @Override
    public synchronized boolean delete(GameMode mode)
            throws IOException {

        if (!exists(mode)) {

            return false;
        }

        return Files.deleteIfExists(
                getFilePath(mode)
        );
    }

    // =====================================================
    // F11 - Completed session protection
    // =====================================================

    /**
     * Checks whether a gameplay session has already completed.
     *
     * <p>Delegates persistent completion checking to the
     * completed-session store.</p>
     *
     * @param sessionId the unique gameplay session identifier
     * @return {@code true} if completion has been recorded
     * @throws NullPointerException if the session identifier is null
     * @throws IOException if completion status cannot be determined
     */
    @Override
    public synchronized boolean isCompleted(UUID sessionId)
            throws IOException {

        return completedSessions.isCompleted(sessionId);
    }

    /**
     * Attempts to record completion of a gameplay session.
     *
     * <p>The completed-session store determines whether this
     * is the first successful completion claim.</p>
     *
     * <p>This operation does not itself remove saved gameplay
     * or submit a leaderboard result.</p>
     *
     * @param sessionId the unique gameplay session identifier
     * @return {@code true} for a successful first-time claim;
     *         {@code false} if completion was already recorded
     * @throws NullPointerException if the session identifier is null
     * @throws IOException if completion cannot be recorded or verified
     */
    @Override
    public synchronized boolean claimCompletion(UUID sessionId)
            throws IOException {

        return completedSessions.claimCompletion(sessionId);
    }
}