package com.comp2042.persistence;

import com.comp2042.model.level.LevelRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileAdventureProgressRepositoryTest {

    @TempDir
    Path tempDirectory;

    private Path progressFile;

    private FileAdventureProgressRepository repository;

    @BeforeEach
    void setUp() {

        progressFile = tempDirectory.resolve(
                "adventure-progress.properties"
        );

        repository =
                new FileAdventureProgressRepository(
                        progressFile
                );
    }

    private long countTemporaryFiles()
            throws IOException {

        try (Stream<Path> paths =
                     Files.list(tempDirectory)) {

            return paths.filter(path ->
                            path.getFileName()
                                    .toString()
                                    .endsWith(".tmp")
                    )
                    .count();
        }
    }

    // Test 1

    @Test
    void shouldUseCorrectDefaultFilePath() {

        Path expected = Path.of(
                System.getProperty("user.home"),
                ".advanced-snake",
                "adventure-progress.properties"
        ).toAbsolutePath().normalize();

        assertEquals(
                expected,
                new FileAdventureProgressRepository()
                        .getFilePath()
        );
    }

    // Test 2

    @Test
    void shouldSupportCustomFilePath() {

        assertEquals(
                progressFile.toAbsolutePath().normalize(),
                repository.getFilePath()
        );

        assertThrows(
                NullPointerException.class,
                () -> new FileAdventureProgressRepository(null)
        );
    }

    // Test 3

    @Test
    void missingFileShouldReturnZeroCompletedLevels()
            throws IOException {

        assertFalse(Files.exists(progressFile));

        assertEquals(0, repository.load());

        assertFalse(Files.exists(progressFile));
    }

    // Test 4

    @Test
    void shouldSaveAndRestoreEachValidProgressValue()
            throws IOException {

        for (int level = 0;
             level <= LevelRepository.getLevelCount();
             level++) {

            repository.save(level);

            assertEquals(level, repository.load());

            assertTrue(
                    Files.isRegularFile(progressFile)
            );
        }
    }

    // Test 5

    @Test
    void progressionShouldSurviveRepositoryRecreation()
            throws IOException {

        repository.save(2);

        FileAdventureProgressRepository reopened =
                new FileAdventureProgressRepository(
                        progressFile
                );

        assertEquals(2, reopened.load());
    }

    // Test 6

    @Test
    void shouldReplaceExistingProgressFile()
            throws IOException {

        repository.save(1);

        repository.save(3);

        assertEquals(3, repository.load());
    }

    // Test 7

    @Test
    void shouldCreateMissingParentDirectories()
            throws IOException {

        Path nestedFile = tempDirectory
                .resolve("nested")
                .resolve("progress")
                .resolve("adventure-progress.properties");

        FileAdventureProgressRepository nested =
                new FileAdventureProgressRepository(
                        nestedFile
                );

        nested.save(1);

        assertTrue(Files.isRegularFile(nestedFile));

        assertEquals(1, nested.load());
    }

    // Test 8

    @Test
    void invalidProgressShouldNotOverwriteExistingFile()
            throws IOException {

        repository.save(2);

        String original =
                Files.readString(progressFile);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(-1)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(
                        LevelRepository.getLevelCount() + 1
                )
        );

        assertEquals(
                original,
                Files.readString(progressFile)
        );

        assertEquals(2, repository.load());
    }

    // Test 9

    @Test
    void shouldRejectUnsupportedFileVersions()
            throws IOException {

        for (String version : List.of("0", "2", "invalid")) {

            Files.writeString(
                    progressFile,
                    "version=" + version
                            + "\nhighestCompletedLevel=1\n"
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 10

    @Test
    void shouldRejectMissingProgressProperties()
            throws IOException {

        for (String content : List.of(
                "",
                "version=1\n",
                "highestCompletedLevel=2\n",
                "version=1\nhighestCompletedLevel=\n")) {

            Files.writeString(
                    progressFile,
                    content
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 11

    @Test
    void shouldRejectInvalidCompletedLevelValues()
            throws IOException {

        for (String level : List.of(
                "-1",
                "1.5",
                "invalid",
                "2147483648",
                Integer.toString(
                        LevelRepository.getLevelCount() + 1
                ))) {

            Files.writeString(
                    progressFile,
                    "version=1\nhighestCompletedLevel="
                            + level
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 12

    @Test
    void shouldPreserveCorruptedProgressFile()
            throws IOException {

        String original =
                "Corrupted Adventure progress";

        Files.writeString(
                progressFile,
                original
        );

        assertThrows(
                IOException.class,
                repository::load
        );

        assertEquals(
                original,
                Files.readString(progressFile)
        );
    }

    // Test 13

    @Test
    void shouldRejectOversizedAndInvalidUtf8Files()
            throws IOException {

        Files.write(
                progressFile,
                new byte[4097]
        );

        assertThrows(
                IOException.class,
                repository::load
        );

        Files.write(
                progressFile,
                new byte[]{
                        (byte) 0xC3,
                        (byte) 0x28
                }
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 14

    @Test
    void successfulSaveShouldRemoveTemporaryFiles()
            throws IOException {

        repository.save(1);

        repository.save(2);

        assertEquals(
                0L,
                countTemporaryFiles()
        );
    }

    // Test 15

    @Test
    void failedSaveShouldRemoveTemporaryFiles()
            throws IOException {

        Files.createDirectories(progressFile);

        Path existingFile =
                progressFile.resolve("existing.txt");

        Files.writeString(
                existingFile,
                "Preserve this file"
        );

        assertThrows(
                IOException.class,
                () -> repository.save(1)
        );

        assertEquals(
                0L,
                countTemporaryFiles()
        );

        assertEquals(
                "Preserve this file",
                Files.readString(existingFile)
        );
    }

    // Test 16

    @Test
    void shouldNotModifyOtherApplicationFiles()
            throws IOException {

        List<String> otherFiles = List.of(
                "leaderboard.tsv",
                "audio-settings.properties",
                "adventure-save.properties",
                "endless-save.properties"
        );

        for (String file : otherFiles) {

            Files.writeString(
                    tempDirectory.resolve(file),
                    "Original " + file
            );
        }

        repository.save(3);

        assertEquals(3, repository.load());

        for (String file : otherFiles) {

            assertEquals(
                    "Original " + file,
                    Files.readString(
                            tempDirectory.resolve(file)
                    )
            );
        }
    }
}