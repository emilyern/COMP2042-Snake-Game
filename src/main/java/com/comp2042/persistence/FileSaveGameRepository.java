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
 */
public final class FileSaveGameRepository
        implements SaveGameRepository {

    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    private static final String ADVENTURE_FILE =
            "adventure-save.properties";

    private static final String ENDLESS_FILE =
            "endless-save.properties";

    private static final String COMPLETED_DIRECTORY =
            "completed-sessions";

    private static final int MAX_FILE_BYTES =
            1_048_576;

    private final Path directory;

    private final CompletedSessionStore completedSessions;

    public FileSaveGameRepository() {

        this(
                Path.of(
                        System.getProperty("user.home"),
                        DIRECTORY_NAME
                )
        );
    }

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

    public Path getDirectory() {

        return directory;
    }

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

    @Override
    public synchronized boolean isCompleted(UUID sessionId)
            throws IOException {

        return completedSessions.isCompleted(sessionId);
    }

    @Override
    public synchronized boolean claimCompletion(UUID sessionId)
            throws IOException {

        return completedSessions.claimCompletion(sessionId);
    }
}