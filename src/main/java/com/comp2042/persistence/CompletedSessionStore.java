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
 * Each completed session has a unique marker file.
 * Atomic file creation prevents repeated completion claims.
 */
public final class CompletedSessionStore {

    private final Path directory;

    public CompletedSessionStore(Path directory) {

        this.directory = Objects.requireNonNull(directory)
                .toAbsolutePath()
                .normalize();
    }

    public Path getDirectory() {

        return directory;
    }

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