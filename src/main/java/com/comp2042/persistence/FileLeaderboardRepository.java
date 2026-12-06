package com.comp2042.persistence;

import com.comp2042.model.Difficulty;
import com.comp2042.model.GameMode;

import com.comp2042.model.leaderboard.Leaderboard;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

import java.time.Instant;

import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

// F09 - Versioned local leaderboard persistence.

/**
 * Provides file-based persistence for leaderboard records.
 *
 * <p>F09 - Stores Adventure and Endless leaderboard records
 * using a versioned, tab-separated UTF-8 file format.</p>
 *
 * <p>Each stored record contains its gameplay category,
 * player name, score, collected coin count and achievement
 * timestamp.</p>
 *
 * <p>Player names are encoded using URL-safe Base64
 * to prevent their contents from interfering with the
 * tab-separated record structure.</p>
 *
 * <p>Loaded records are validated using the leaderboard
 * category and entry models. Ranking rules remain the
 * responsibility of {@link Leaderboard}.</p>
 *
 * <p>A missing file produces an empty leaderboard.
 * Invalid file headers or records are reported through
 * input/output exceptions instead of silently discarding
 * existing leaderboard information.</p>
 *
 * <p>Saving uses temporary-file replacement, with atomic
 * movement attempted where supported by the file system.</p>
 *
 * @see LeaderboardRepository
 * @see Leaderboard
 * @see LeaderboardCategory
 * @see LeaderboardEntry
 */
public final class FileLeaderboardRepository
        implements LeaderboardRepository {

    /** Header identifying the supported leaderboard file format. */
    private static final String FILE_HEADER =
            "SNAKE_LEADERBOARD_V1";

    /** Application storage directory within the user's home directory. */
    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    /** Filename used for persistent leaderboard records. */
    private static final String FILE_NAME =
            "leaderboard.tsv";

    /** Number of fields required in each stored leaderboard record. */
    private static final int FIELD_COUNT = 7;

    /** Tab character separating individual record fields. */
    private static final String SEPARATOR = "\t";

    /**
     * Defines a consistent ordering for categories during serialisation.
     *
     * <p>Categories are ordered first by game mode name,
     * then by level number and finally by difficulty name.</p>
     *
     * <p>A category without a difficulty uses an empty
     * string for the final comparison.</p>
     *
     * <p>This comparator controls category ordering in the
     * stored file rather than ranking players within
     * an individual category.</p>
     */
    private static final Comparator<LeaderboardCategory>
            CATEGORY_ORDER = Comparator

            .comparing(
                    (LeaderboardCategory category) ->
                            category.mode().name()
            )

            .thenComparingInt(
                    LeaderboardCategory::levelNumber
            )

            .thenComparing(
                    category -> category.difficulty() == null
                            ? ""
                            : category.difficulty().name()
            );

    /** Absolute and normalised leaderboard file path. */
    private final Path filePath;

    // =====================================================
    // Constructors
    // =====================================================

    /**
     * Creates a repository using the default leaderboard file.
     *
     * <p>The default file is located within the application's
     * storage directory in the user's home directory.</p>
     */
    public FileLeaderboardRepository() {

        this(defaultFilePath());
    }

    /**
     * Creates a repository using a specified leaderboard file.
     *
     * <p>The supplied path is converted to an absolute
     * and normalised representation.</p>
     *
     * <p>Providing a custom file path supports independent
     * testing without modifying actual player records.</p>
     *
     * @param filePath the path of the leaderboard file
     * @throws NullPointerException if the file path is null
     * @throws IllegalArgumentException if the normalised
     *         path does not identify a filename
     */
    public FileLeaderboardRepository(Path filePath) {

        this.filePath = Objects.requireNonNull(
                filePath,
                "Leaderboard file path must not be null"
        ).toAbsolutePath().normalize();

        if (this.filePath.getFileName() == null) {

            throw new IllegalArgumentException(
                    "Leaderboard path must identify a file"
            );
        }
    }

    // =====================================================
    // Default storage location
    // =====================================================

    /**
     * Resolves the default leaderboard file location.
     *
     * @return the leaderboard path within the user's home directory
     */
    public static Path defaultFilePath() {

        return Path.of(
                System.getProperty("user.home"),
                DIRECTORY_NAME,
                FILE_NAME
        );
    }

    /**
     * Returns the configured leaderboard file path.
     *
     * @return the absolute and normalised file path
     */
    public Path getFilePath() {

        return filePath;
    }

    // =====================================================
    // Load leaderboard
    // =====================================================

    /**
     * Loads and reconstructs the persisted leaderboard.
     *
     * <p>Creates an initially empty leaderboard and
     * attempts to open the configured UTF-8 file.</p>
     *
     * <p>A missing file returns the empty leaderboard,
     * representing the absence of previously saved records.</p>
     *
     * <p>Existing files must begin with the supported
     * format header. Subsequent non-blank lines are parsed
     * as individual leaderboard records.</p>
     *
     * <p>Each loaded record is validated before being
     * added to the leaderboard. Invalid records include
     * their source line number in the reported exception.</p>
     *
     * <p>This operation does not modify the stored file.</p>
     *
     * @return the reconstructed leaderboard, or an empty
     *         leaderboard when the file does not exist
     * @throws IOException if the file cannot be read,
     *         its format is unsupported or a record is invalid
     */
    @Override
    public Leaderboard load() throws IOException {

        Leaderboard leaderboard =
                new Leaderboard();

        BufferedReader reader;

        try {

            reader = Files.newBufferedReader(
                    filePath,
                    StandardCharsets.UTF_8
            );

        } catch (NoSuchFileException exception) {

            // First launch: no saved leaderboard exists.

            return leaderboard;
        }

        try (reader) {

            String header = reader.readLine();

            validateHeader(header);

            String line;

            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {

                    continue;
                }

                loadEntry(
                        leaderboard,
                        line,
                        lineNumber
                );
            }
        }

        return leaderboard;
    }

    /**
     * Validates the leaderboard file format header.
     *
     * <p>The header must exactly match the supported
     * format identifier. Missing headers and unsupported
     * format versions are rejected.</p>
     *
     * @param header the first line of the stored file
     * @throws IOException if the header is invalid or unsupported
     */
    private void validateHeader(String header)
            throws IOException {

        if (!FILE_HEADER.equals(header)) {

            throw new IOException(
                    "Invalid or unsupported leaderboard file format"
            );
        }
    }

    /**
     * Parses and loads an individual leaderboard record.
     *
     * <p>The stored line must contain exactly seven
     * tab-separated fields. Empty fields are preserved
     * during splitting so that categories without
     * a difficulty remain correctly represented.</p>
     *
     * <p>The gameplay category and leaderboard entry
     * are reconstructed using their respective models.</p>
     *
     * <p>Records are rejected when their category has
     * already reached the supported entry limit or
     * the leaderboard rejects the submitted score.</p>
     *
     * <p>Invalid category information, numerical values,
     * timestamps and player name encodings are reported
     * as input/output exceptions containing the line number.</p>
     *
     * @param leaderboard the leaderboard receiving the record
     * @param line the stored tab-separated record
     * @param lineNumber the one-based source file line number
     * @throws IOException if the record cannot be parsed,
     *         validated or added to the leaderboard
     */
    private void loadEntry(
            Leaderboard leaderboard,
            String line,
            int lineNumber) throws IOException {

        try {

            String[] fields =
                    line.split(SEPARATOR, -1);

            if (fields.length != FIELD_COUNT) {

                throw new IllegalArgumentException(
                        "Incorrect number of fields"
                );
            }

            LeaderboardCategory category =
                    parseCategory(fields);

            LeaderboardEntry entry =
                    parseEntry(fields);

            if (leaderboard.getEntryCount(category)
                    >= Leaderboard.MAX_ENTRIES) {

                throw new IllegalArgumentException(
                        "Leaderboard category exceeds entry limit"
                );
            }

            if (!leaderboard.recordScore(
                    category,
                    entry)) {

                throw new IllegalArgumentException(
                        "Invalid leaderboard score"
                );
            }

        } catch (IllegalArgumentException
                 | java.time.DateTimeException
                 | java.nio.charset.CharacterCodingException
                exception) {

            throw new IOException(
                    "Invalid leaderboard record at line "
                            + lineNumber,
                    exception
            );
        }
    }

    /**
     * Reconstructs a leaderboard category from stored fields.
     *
     * <p>The first three fields represent the gameplay
     * mode, optional difficulty and level number.</p>
     *
     * <p>An empty difficulty field is represented by null.
     * The category model validates the resulting
     * combination of mode, difficulty and level number.</p>
     *
     * @param fields the validated record field array
     * @return the reconstructed leaderboard category
     * @throws IllegalArgumentException if an enum value,
     *         level number or category combination is invalid
     */
    private LeaderboardCategory parseCategory(
            String[] fields) {

        GameMode mode =
                GameMode.valueOf(fields[0]);

        Difficulty difficulty =
                fields[1].isEmpty()
                        ? null
                        : Difficulty.valueOf(fields[1]);

        int levelNumber =
                Integer.parseInt(fields[2]);

        return new LeaderboardCategory(
                mode,
                difficulty,
                levelNumber
        );
    }

    /**
     * Reconstructs a leaderboard entry from stored fields.
     *
     * <p>Decodes the stored player name and parses the
     * score, collected coin count and achievement timestamp.</p>
     *
     * <p>The entry constructor validates the reconstructed
     * values according to the leaderboard model's rules.</p>
     *
     * @param fields the validated record field array
     * @return the reconstructed leaderboard entry
     * @throws IllegalArgumentException if the encoded name,
     *         numerical values or entry data are invalid
     * @throws java.time.DateTimeException if the timestamp is invalid
     * @throws java.nio.charset.CharacterCodingException
     *         if the decoded name contains invalid UTF-8
     */
    private LeaderboardEntry parseEntry(
            String[] fields)
            throws java.nio.charset.CharacterCodingException {

        String playerName =
                decodeName(fields[3]);

        int score =
                Integer.parseInt(fields[4]);

        int coinsCollected =
                Integer.parseInt(fields[5]);

        Instant achievedAt =
                Instant.parse(fields[6]);

        return new LeaderboardEntry(
                playerName,
                score,
                coinsCollected,
                achievedAt
        );
    }

    // =====================================================
    // Save leaderboard
    // =====================================================

    /**
     * Persists the supplied leaderboard.
     *
     * <p>Creates the destination directory when required.
     * The leaderboard is written to a temporary file
     * within the same directory before replacing the
     * destination file.</p>
     *
     * <p>The existing leaderboard is not replaced until
     * writing the temporary file has completed successfully.</p>
     *
     * <p>Any remaining temporary file is removed
     * in a finally block.</p>
     *
     * @param leaderboard the leaderboard containing records to persist
     * @throws NullPointerException if the leaderboard is null
     * @throws IOException if directory creation, writing,
     *         replacement or temporary-file cleanup fails
     */
    @Override
    public void save(Leaderboard leaderboard)
            throws IOException {

        Objects.requireNonNull(
                leaderboard,
                "Leaderboard must not be null"
        );

        Path parent =
                filePath.getParent();

        Files.createDirectories(parent);

        // Write to a temporary file first so a failed write
        // does not damage the existing leaderboard.

        Path temporaryFile =
                Files.createTempFile(
                        parent,
                        "leaderboard-",
                        ".tmp"
                );

        try {

            writeLeaderboard(
                    leaderboard,
                    temporaryFile
            );

            replaceLeaderboardFile(
                    temporaryFile
            );

        } finally {

            Files.deleteIfExists(
                    temporaryFile
            );
        }
    }

    /**
     * Writes a leaderboard snapshot to the temporary file.
     *
     * <p>Obtains a snapshot of the leaderboard and sorts
     * its categories using {@link #CATEGORY_ORDER} to
     * produce consistent category ordering.</p>
     *
     * <p>Writes the versioned file header followed by
     * each leaderboard entry in tab-separated format.</p>
     *
     * <p>Entries within each category retain the order
     * provided by the leaderboard snapshot.</p>
     *
     * <p>The writer is automatically closed through
     * a try-with-resources statement.</p>
     *
     * @param leaderboard the leaderboard supplying the snapshot
     * @param temporaryFile the temporary destination file
     * @throws IOException if the leaderboard cannot be written
     */
    private void writeLeaderboard(
            Leaderboard leaderboard,
            Path temporaryFile) throws IOException {

        Map<
                LeaderboardCategory,
                List<LeaderboardEntry>
                > snapshot =
                leaderboard.snapshot();

        List<LeaderboardCategory> categories =
                snapshot.keySet()
                        .stream()
                        .sorted(CATEGORY_ORDER)
                        .toList();

        try (BufferedWriter writer =
                     Files.newBufferedWriter(
                             temporaryFile,
                             StandardCharsets.UTF_8
                     )) {

            writer.write(FILE_HEADER);

            writer.newLine();

            for (LeaderboardCategory category
                    : categories) {

                for (LeaderboardEntry entry
                        : snapshot.get(category)) {

                    writer.write(
                            serialiseEntry(
                                    category,
                                    entry
                            )
                    );

                    writer.newLine();
                }
            }
        }
    }

    /**
     * Converts a leaderboard record into its stored representation.
     *
     * <p>Serialises the following seven fields:</p>
     *
     * <ol>
     *     <li>Gameplay mode.</li>
     *     <li>Difficulty, or an empty field when absent.</li>
     *     <li>Adventure level number.</li>
     *     <li>Base64-encoded player name.</li>
     *     <li>Score points.</li>
     *     <li>Collected coin count.</li>
     *     <li>Achievement timestamp.</li>
     * </ol>
     *
     * <p>The fields are separated by tab characters.
     * Player names are encoded to protect the record structure.</p>
     *
     * @param category the gameplay category of the record
     * @param entry the leaderboard entry to serialise
     * @return the tab-separated record representation
     */
    private String serialiseEntry(
            LeaderboardCategory category,
            LeaderboardEntry entry) {

        String difficulty =
                category.difficulty() == null
                        ? ""
                        : category.difficulty().name();

        return String.join(
                SEPARATOR,

                category.mode().name(),

                difficulty,

                String.valueOf(
                        category.levelNumber()
                ),

                encodeName(
                        entry.playerName()
                ),

                String.valueOf(
                        entry.score()
                ),

                String.valueOf(
                        entry.coinsCollected()
                ),

                entry.achievedAt().toString()
        );
    }

    // =====================================================
    // Safe file replacement
    // =====================================================

    /**
     * Replaces the destination leaderboard file.
     *
     * <p>Attempts atomic movement of the fully written
     * temporary file to the configured destination.</p>
     *
     * <p>When atomic movement is unsupported, ordinary
     * replacement is used as a compatibility fallback.</p>
     *
     * <p>The fallback does not provide the same atomicity
     * guarantee as an atomic move.</p>
     *
     * @param temporaryFile the fully written temporary leaderboard file
     * @throws IOException if the destination file cannot be replaced
     */
    private void replaceLeaderboardFile(
            Path temporaryFile) throws IOException {

        try {

            Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException exception) {

            // Fallback for file systems without atomic moves.

            Files.move(
                    temporaryFile,
                    filePath,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }

    // =====================================================
    // Player name encoding
    // =====================================================

    /**
     * Encodes a player name for persistent storage.
     *
     * <p>Converts the original name into UTF-8 bytes
     * and applies URL-safe Base64 encoding without
     * padding characters.</p>
     *
     * <p>The encoded representation prevents player name
     * contents from interfering with field separators.</p>
     *
     * <p>Base64 is a reversible encoding mechanism,
     * not encryption.</p>
     *
     * @param name the original player name
     * @return the URL-safe Base64 representation of the name
     */
    private String encodeName(String name) {

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        name.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    /**
     * Decodes a stored player name.
     *
     * <p>Decodes the URL-safe Base64 representation
     * and reconstructs the original UTF-8 string.</p>
     *
     * <p>Uses a character decoder that reports invalid
     * UTF-8 data rather than silently substituting
     * replacement characters.</p>
     *
     * @param encodedName the stored Base64 representation
     * @return the reconstructed player name
     * @throws IllegalArgumentException if the Base64
     *         representation is invalid
     * @throws java.nio.charset.CharacterCodingException
     *         if the decoded bytes contain invalid UTF-8
     */
    private String decodeName(String encodedName)
            throws java.nio.charset.CharacterCodingException {

        byte[] decoded =
                Base64.getUrlDecoder()
                        .decode(encodedName);

        return StandardCharsets.UTF_8
                .newDecoder()
                .decode(
                        ByteBuffer.wrap(decoded)
                )
                .toString();
    }
}