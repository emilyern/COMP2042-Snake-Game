package com.comp2042.persistence;

import java.io.IOException;

import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

import java.util.Objects;
import java.util.UUID;

/**
 * F11 - Persistent record of completed gameplay sessions.
 *
 * <p>Each completed session has a unique marker file.
 * Atomic file creation prevents repeated completion claims.</p>
 *
 * <p>Marker filenames are derived from unique gameplay
 * session identifiers. Completion information remains
 * available across application restarts.</p>
 *
 * <p>Existing markers are validated as regular files
 * without following symbolic links at the marker path.</p>
 *
 * <p>This class records completion status independently
 * of saved gameplay contents and leaderboard records.
 * The calling service is responsible for coordinating
 * those operations.</p>
 *
 * @see SaveGameRepository
 * @see FileSaveGameRepository
 * @see com.comp2042.model.save.SaveGameService
 */
public final class CompletedSessionStore {

    /** Absolute, normalised directory containing completion markers. */
    private final Path directory;

    /**
     * Creates a completed-session store.
     *
     * <p>The supplied directory is converted to an
     * absolute and normalised path. The directory
     * is created when a completion claim is recorded.</p>
     *
     * @param directory the directory containing completion markers
     * @throws NullPointerException if the directory is null
     */
    public CompletedSessionStore(Path directory) {

        this.directory = Objects.requireNonNull(directory)
                .toAbsolutePath()
                .normalize();
    }

    /**
     * Returns the directory containing completed-session markers.
     *
     * @return the absolute and normalised storage directory
     */
    public Path getDirectory() {

        return directory;
    }

    /**
     * Resolves the marker path for a gameplay session.
     *
     * <p>Uses the session identifier followed by the
     * {@code .completed} filename extension.</p>
     *
     * @param sessionId the unique gameplay session identifier
     * @return the corresponding completion marker path
     * @throws NullPointerException if the session identifier is null
     */
    private Path markerPath(UUID sessionId) {

        Objects.requireNonNull(
                sessionId,
                "Session ID must not be null"
        );

        return directory.resolve(
                sessionId + ".completed"
        );
    }

    // =====================================================
    // Check completed session
    // =====================================================

    /**
     * Determines whether completion has been recorded
     * for the specified gameplay session.
     *
     * <p>The marker's file attributes are read without
     * following symbolic links at the marker path.</p>
     *
     * <p>A regular marker file indicates that the session
     * has completed. A missing marker indicates that
     * completion has not been recorded.</p>
     *
     * <p>An existing marker that is not a regular file
     * is treated as an invalid storage condition rather
     * than an uncompleted session.</p>
     *
     * @param sessionId the gameplay session identifier
     * @return {@code true} if a valid completion marker exists;
     *         otherwise {@code false}
     * @throws NullPointerException if the session identifier is null
     * @throws IOException if the marker is invalid or its
     *         attributes cannot be read
     */
    public boolean isCompleted(UUID sessionId)
            throws IOException {

        Path marker = markerPath(sessionId);

        try {

            BasicFileAttributes attributes =
                    Files.readAttributes(
                            marker,
                            BasicFileAttributes.class,
                            LinkOption.NOFOLLOW_LINKS
                    );

            if (!attributes.isRegularFile()) {

                throw new IOException(
                        "Invalid completed session marker"
                );
            }

            return true;

        } catch (NoSuchFileException exception) {

            return false;
        }
    }

    // =====================================================
    // Claim session completion
    // =====================================================

    /**
     * Attempts to record completion for a gameplay session.
     *
     * <p>Creates the storage directory when necessary,
     * then attempts to create a new completion marker.</p>
     *
     * <p>File creation is atomic with respect to checking
     * whether the marker already exists. Consequently,
     * an existing marker cannot be silently overwritten
     * by another completion claim.</p>
     *
     * <p>If a marker already exists, its validity is
     * verified through {@link #isCompleted(UUID)}.</p>
     *
     * <p>A valid existing marker causes the operation
     * to return false. Invalid or unverifiable completion
     * markers result in an input/output failure.</p>
     *
     * @param sessionId the unique gameplay session identifier
     * @return {@code true} if a new marker was created;
     *         {@code false} if completion was already recorded
     * @throws NullPointerException if the session identifier is null
     * @throws IOException if the marker cannot be created
     *         or existing completion cannot be verified
     */
    public boolean claimCompletion(UUID sessionId)
            throws IOException {

        Path marker = markerPath(sessionId);

        Files.createDirectories(directory);

        try {

            // File creation fails if a completion
            // marker already exists for this session.

            Files.createFile(marker);

            return true;

        } catch (FileAlreadyExistsException exception) {

            if (!isCompleted(sessionId)) {

                throw new IOException(
                        "Unable to verify session completion",
                        exception
                );
            }

            return false;
        }
    }
}