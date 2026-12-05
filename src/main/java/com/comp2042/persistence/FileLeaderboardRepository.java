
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
public final class FileLeaderboardRepository
        implements LeaderboardRepository {

    private static final String FILE_HEADER =
            "SNAKE_LEADERBOARD_V1";

    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    private static final String FILE_NAME =
            "leaderboard.tsv";

    private static final int FIELD_COUNT = 7;

    private static final String SEPARATOR = "\t";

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

    private final Path filePath;

    // =====================================================
    // Constructors
    // =====================================================

    public FileLeaderboardRepository() {

        this(defaultFilePath());
    }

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

    public static Path defaultFilePath() {

        return Path.of(
                System.getProperty("user.home"),
                DIRECTORY_NAME,
                FILE_NAME
        );
    }

    public Path getFilePath() {

        return filePath;
    }

    // =====================================================
    // Load leaderboard
    // =====================================================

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

    private void validateHeader(String header)
            throws IOException {

        if (!FILE_HEADER.equals(header)) {

            throw new IOException(
                    "Invalid or unsupported leaderboard file format"
            );
        }
    }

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

    private String encodeName(String name) {

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(
                        name.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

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
