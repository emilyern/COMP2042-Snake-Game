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
 * <p>Progression is stored independently of saved gameplay,
 * leaderboard records and audio preferences.</p>
 *
 * <p>Uses a versioned UTF-8 properties file to store
 * the highest completed Adventure level.</p>
 *
 * <p>Loaded files are checked for excessive size,
 * unsupported format versions, missing progression
 * values and invalid completed level numbers.</p>
 *
 * <p>A missing file represents a new Adventure with
 * no completed levels. Invalid files produce an
 * input/output exception rather than silently resetting
 * existing progression.</p>
 *
 * <p>Saving uses a temporary file followed by replacement
 * of the destination file. Atomic replacement is attempted
 * where supported by the underlying file system.</p>
 *
 * <p>Loading and saving are synchronised on the individual
 * repository instance.</p>
 *
 * @see AdventureProgressRepository
 * @see LevelRepository
 * @see com.comp2042.model.level.AdventureProgressService
 */
public final class FileAdventureProgressRepository
        implements AdventureProgressRepository {

    /** Application storage directory within the user's home directory. */
    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    /** Filename used for persisted Adventure progression. */
    private static final String FILE_NAME =
            "adventure-progress.properties";

    /** Supported Adventure progression file format version. */
    private static final String FORMAT_VERSION = "1";

    /** Maximum accepted progression file size in bytes. */
    private static final int MAX_FILE_BYTES = 4096;

    /** Absolute, normalised path of the progression file. */
    private final Path filePath;

    /**
     * Creates a repository using the default progression file.
     *
     * <p>The file is located inside the application's
     * storage directory within the user's home directory.</p>
     */
    public FileAdventureProgressRepository() {

        this(Path.of(
                System.getProperty("user.home"),
                DIRECTORY_NAME,
                FILE_NAME
        ));
    }

    /**
     * Creates a repository using a specified file path.
     *
     * <p>The path is converted into an absolute and
     * normalised representation.</p>
     *
     * <p>Providing an explicit path supports independent
     * testing using temporary directories without modifying
     * the player's actual Adventure progression.</p>
     *
     * @param filePath the destination progression file
     * @throws NullPointerException if the file path is null
     * @throws IllegalArgumentException if the normalised
     *         path does not identify a filename
     */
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

    /**
     * Returns the configured Adventure progression file path.
     *
     * @return the absolute and normalised file path
     */
    public Path getFilePath() {

        return filePath;
    }

    // =====================================================
    // Load Adventure progression
    // =====================================================

    /**
     * Loads and validates persisted Adventure progression.
     *
     * <p>Reads at most one byte beyond the supported
     * file-size limit to detect oversized files without
     * reading their complete contents.</p>
     *
     * <p>A missing progression file returns zero,
     * representing a new Adventure with no completed levels.</p>
     *
     * <p>The file is decoded as UTF-8 and parsed using
     * the Java properties format. The stored format version
     * must match the supported version.</p>
     *
     * <p>The highest completed level must be present,
     * non-blank, parseable as an integer and within
     * the supported Adventure level range.</p>
     *
     * <p>Invalid file contents are reported through
     * an input/output exception. The original file
     * is not modified by this operation.</p>
     *
     * @return the highest completed Adventure level,
     *         or zero when no progression file exists
     * @throws IOException if the file cannot be read,
     *         exceeds the size limit, uses an unsupported
     *         version or contains invalid progression data
     */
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

    /**
     * Persists the highest completed Adventure level.
     *
     * <p>The progression value is validated before
     * any file-writing operations are performed.</p>
     *
     * <p>The supported format version and completed
     * level number are stored as properties.</p>
     *
     * <p>The destination directory is created when
     * necessary. The properties are written to a temporary
     * file in the same directory using UTF-8 encoding.</p>
     *
     * <p>After writing completes, the temporary file
     * replaces the destination progression file through
     * {@link #replaceFile(Path)}.</p>
     *
     * <p>The temporary file is removed in a finally
     * block if it remains after the replacement attempt.</p>
     *
     * @param highestCompletedLevel the highest completed
     *                              Adventure level
     * @throws IllegalArgumentException if the completed level
     *         is outside the supported range
     * @throws IOException if directory creation, file writing,
     *         replacement or temporary-file cleanup fails
     */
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

    /**
     * Replaces the destination progression file
     * with the newly written temporary file.
     *
     * <p>Attempts an atomic move first to reduce the
     * risk of exposing partially written progression data.</p>
     *
     * <p>If atomic movement is unsupported by the
     * underlying file system, ordinary replacement is used
     * as a compatibility fallback.</p>
     *
     * <p>The fallback does not provide the same atomicity
     * guarantee as an atomic move.</p>
     *
     * @param temporaryFile the fully written temporary file
     * @throws IOException if the destination file
     *         cannot be replaced
     */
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

    /**
     * Validates the highest completed Adventure level.
     *
     * <p>Zero represents a new Adventure with no
     * completed levels.</p>
     *
     * <p>The maximum permitted value is obtained from
     * {@link LevelRepository#getLevelCount()}, avoiding
     * duplicated assumptions about the number of
     * configured Adventure levels.</p>
     *
     * @param highestCompletedLevel the progression value to validate
     * @throws IllegalArgumentException if the value is negative
     *         or exceeds the configured number of Adventure levels
     */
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