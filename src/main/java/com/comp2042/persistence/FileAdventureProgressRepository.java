package com.comp2042.persistence;

import com.comp2042.model.level.LevelRepository;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.Writer;

import java.nio.charset.StandardCharsets;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.util.Objects;
import java.util.Properties;

/**
 * F11 - File-based storage for Adventure progression.
 *
 * Progression is stored independently of saved gameplay,
 * leaderboard records and audio preferences.
 */
public final class FileAdventureProgressRepository
        implements AdventureProgressRepository {

    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    private static final String FILE_NAME =
            "adventure-progress.properties";

    private static final String FORMAT_VERSION = "1";

    private static final int MAX_FILE_BYTES = 4096;

    private final Path filePath;

    public FileAdventureProgressRepository() {

        this(Path.of(
                System.getProperty("user.home"),
                DIRECTORY_NAME,
                FILE_NAME
        ));
    }

    public FileAdventureProgressRepository(Path filePath) {

        this.filePath = Objects.requireNonNull(filePath)
                .toAbsolutePath()
                .normalize();

        if (this.filePath.getFileName() == null) {

            throw new IllegalArgumentException(
                    "Progress path must identify a file"
            );
        }
    }

    public Path getFilePath() {

        return filePath;
    }

    // =====================================================
    // Load Adventure progression
    // =====================================================

    @Override
    public synchronized int load() throws IOException {

        byte[] contents;

        try (InputStream input =
                     Files.newInputStream(filePath)) {

            contents = input.readNBytes(
                    MAX_FILE_BYTES + 1
            );

        } catch (NoSuchFileException exception) {

            // First application launch.
            // Level 1 is available by default.

            return 0;
        }

        if (contents.length > MAX_FILE_BYTES) {

            throw new IOException(
                    "Adventure progress file is too large"
            );
        }

        Properties properties = new Properties();

        try (Reader reader = new InputStreamReader(
                new ByteArrayInputStream(contents),
                StandardCharsets.UTF_8.newDecoder()
        )) {

            properties.load(reader);

        } catch (IllegalArgumentException exception) {

            throw new IOException(
                    "Invalid Adventure progress file",
                    exception
            );
        }

        String version =
                properties.getProperty("version");

        if (!FORMAT_VERSION.equals(version)) {

            throw new IOException(
                    "Unsupported Adventure progress version"
            );
        }

        String completed =
                properties.getProperty(
                        "highestCompletedLevel"
                );

        if (completed == null || completed.isBlank()) {

            throw new IOException(
                    "Missing completed level information"
            );
        }

        try {

            int highestCompletedLevel =
                    Integer.parseInt(completed.strip());

            validateLevel(highestCompletedLevel);

            return highestCompletedLevel;

        } catch (IllegalArgumentException exception) {

            throw new IOException(
                    "Invalid Adventure progression value",
                    exception
            );
        }
    }

    // =====================================================
    // Save Adventure progression
    // =====================================================

    @Override
    public synchronized void save(
            int highestCompletedLevel)
            throws IOException {

        validateLevel(highestCompletedLevel);

        Properties properties = new Properties();

        properties.setProperty(
                "version",
                FORMAT_VERSION
        );

        properties.setProperty(
                "highestCompletedLevel",
                Integer.toString(highestCompletedLevel)
        );

        Path parent = filePath.getParent();

        Files.createDirectories(parent);

        Path temporaryFile = Files.createTempFile(
                parent,
                "adventure-progress-",
                ".tmp"
        );

        try {

            try (Writer writer = Files.newBufferedWriter(
                    temporaryFile,
                    StandardCharsets.UTF_8
            )) {

                properties.store(
                        writer,
                        "Advanced Snake - Adventure Progress"
                );
            }

            replaceFile(temporaryFile);

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    // =====================================================
    // Safe file replacement
    // =====================================================

    private void replaceFile(Path temporaryFile)
            throws IOException {

        try {

            Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException exception) {

            Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    // =====================================================
    // Progress validation
    // =====================================================

    private static void validateLevel(
            int highestCompletedLevel) {

        if (highestCompletedLevel < 0
                || highestCompletedLevel
                > LevelRepository.getLevelCount()) {

            throw new IllegalArgumentException(
                    "Completed level is outside the "
                            + "supported Adventure range"
            );
        }
    }
}