
package com.comp2042.persistence;

import com.comp2042.audio.AudioSettings;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.Reader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.Properties;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class FileAudioSettingsRepositoryTest {

    @TempDir
    Path tempDirectory;

    private Path settingsFile;

    private FileAudioSettingsRepository repository;

    @BeforeEach
    void setUp() {

        settingsFile =
                tempDirectory.resolve(
                        "audio-settings.properties"
                );

        repository =
                new FileAudioSettingsRepository(
                        settingsFile
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private String validSettingsContent() {

        return """
                version=1
                music.enabled=true
                soundEffects.enabled=true
                music.volume=0.5
                soundEffects.volume=0.7
                """;
    }

    private void writeSettings(
            String content) throws IOException {

        Files.writeString(
                settingsFile,
                content,
                StandardCharsets.UTF_8
        );
    }

    private long countTemporaryFiles(
            Path directory) throws IOException {

        try (Stream<Path> files =
                     Files.list(directory)) {

            return files
                    .filter(path ->
                            path.getFileName()
                                    .toString()
                                    .endsWith(".tmp")
                    )
                    .count();
        }
    }

    // =====================================================
    // Constructor and path validation
    // =====================================================

    // Test 1

    @Test
    void shouldUseCorrectDefaultFilePath() {

        FileAudioSettingsRepository defaultRepository =
                new FileAudioSettingsRepository();

        Path expectedPath =
                Path.of(
                                System.getProperty("user.home"),
                                ".advanced-snake",
                                "audio-settings.properties"
                        )
                        .toAbsolutePath()
                        .normalize();

        assertEquals(
                expectedPath,
                defaultRepository.getFilePath()
        );
    }

    // Test 2

    @Test
    void shouldSupportCustomFilePath() {

        assertEquals(
                settingsFile.toAbsolutePath().normalize(),
                repository.getFilePath()
        );
    }

    // Test 3

    @Test
    void shouldRejectNullFilePath() {

        assertThrows(
                NullPointerException.class,
                () -> new FileAudioSettingsRepository(null)
        );
    }

    // Test 4

    @Test
    void shouldNormaliseFilePath() {

        Path unnormalised =
                tempDirectory
                        .resolve("temporary")
                        .resolve("..")
                        .resolve("audio-settings.properties");

        FileAudioSettingsRepository customRepository =
                new FileAudioSettingsRepository(
                        unnormalised
                );

        assertEquals(
                settingsFile.toAbsolutePath().normalize(),
                customRepository.getFilePath()
        );
    }

    // =====================================================
    // Default configuration
    // =====================================================

    // Test 5

    @Test
    void missingFileShouldReturnDefaultSettings()
            throws IOException {

        assertFalse(
                Files.exists(settingsFile)
        );

        assertEquals(
                AudioSettings.defaults(),
                repository.load()
        );

        assertFalse(
                Files.exists(settingsFile)
        );
    }

    // Test 6

    @Test
    void loadingShouldNotCreateMissingDirectories()
            throws IOException {

        Path nestedDirectory =
                tempDirectory
                        .resolve("missing")
                        .resolve("settings");

        Path nestedFile =
                nestedDirectory.resolve(
                        "audio-settings.properties"
                );

        FileAudioSettingsRepository nestedRepository =
                new FileAudioSettingsRepository(
                        nestedFile
                );

        assertEquals(
                AudioSettings.defaults(),
                nestedRepository.load()
        );

        assertFalse(
                Files.exists(nestedDirectory)
        );
    }

    // =====================================================
    // Saving and loading
    // =====================================================

    // Test 7

    @Test
    void shouldSaveDefaultSettings()
            throws IOException {

        repository.save(
                AudioSettings.defaults()
        );

        assertTrue(
                Files.isRegularFile(settingsFile)
        );

        assertEquals(
                AudioSettings.defaults(),
                repository.load()
        );
    }

    // Test 8

    @Test
    void shouldSaveAndLoadCustomSettings()
            throws IOException {

        AudioSettings customSettings =
                new AudioSettings(
                        false,
                        true,
                        0.25,
                        0.85
                );

        repository.save(customSettings);

        assertEquals(
                customSettings,
                repository.load()
        );
    }

    // Test 9

    @Test
    void shouldRestoreSettingsAcrossRepositoryInstances()
            throws IOException {

        AudioSettings settings =
                new AudioSettings(
                        true,
                        false,
                        0.35,
                        0.9
                );

        repository.save(settings);

        FileAudioSettingsRepository reopenedRepository =
                new FileAudioSettingsRepository(
                        settingsFile
                );

        assertEquals(
                settings,
                reopenedRepository.load()
        );
    }

    // Test 10

    @Test
    void shouldCreateParentDirectoriesWhenSaving()
            throws IOException {

        Path nestedFile =
                tempDirectory
                        .resolve("advanced-snake")
                        .resolve("preferences")
                        .resolve("audio-settings.properties");

        FileAudioSettingsRepository nestedRepository =
                new FileAudioSettingsRepository(
                        nestedFile
                );

        nestedRepository.save(
                AudioSettings.defaults()
        );

        assertTrue(
                Files.isDirectory(
                        nestedFile.getParent()
                )
        );

        assertTrue(
                Files.isRegularFile(nestedFile)
        );

        assertEquals(
                AudioSettings.defaults(),
                nestedRepository.load()
        );
    }

    // Test 11

    @Test
    void shouldReplacePreviouslySavedSettings()
            throws IOException {

        AudioSettings original =
                AudioSettings.defaults();

        AudioSettings updated =
                new AudioSettings(
                        false,
                        false,
                        0.2,
                        0.3
                );

        repository.save(original);

        repository.save(updated);

        assertEquals(
                updated,
                repository.load()
        );

        assertNotEquals(
                original,
                repository.load()
        );
    }

    // Test 12

    @Test
    void shouldPreserveAllEnabledAndDisabledCombinations()
            throws IOException {

        boolean[] states = {
                true,
                false
        };

        for (boolean musicEnabled : states) {

            for (boolean effectsEnabled : states) {

                AudioSettings settings =
                        new AudioSettings(
                                musicEnabled,
                                effectsEnabled,
                                0.4,
                                0.8
                        );

                repository.save(settings);

                assertEquals(
                        settings,
                        repository.load()
                );
            }
        }
    }

    // Test 13

    @Test
    void shouldPreserveMinimumAndMaximumVolumes()
            throws IOException {

        double[] volumes = {
                0.0,
                1.0
        };

        for (double musicVolume : volumes) {

            for (double effectsVolume : volumes) {

                AudioSettings settings =
                        new AudioSettings(
                                true,
                                true,
                                musicVolume,
                                effectsVolume
                        );

                repository.save(settings);

                assertEquals(
                        settings,
                        repository.load()
                );
            }
        }
    }

    // Test 14

    @Test
    void shouldPreserveConfiguredVolumesWhenDisabled()
            throws IOException {

        AudioSettings settings =
                new AudioSettings(
                        false,
                        false,
                        0.65,
                        0.95
                );

        repository.save(settings);

        AudioSettings loaded =
                repository.load();

        assertFalse(loaded.musicEnabled());

        assertFalse(loaded.soundEffectsEnabled());

        assertEquals(
                0.65,
                loaded.musicVolume()
        );

        assertEquals(
                0.95,
                loaded.soundEffectsVolume()
        );

        assertEquals(
                0.0,
                loaded.effectiveMusicVolume()
        );

        assertEquals(
                0.0,
                loaded.effectiveSoundEffectsVolume()
        );
    }

    // Test 15

    @Test
    void shouldPreserveVolumePrecision()
            throws IOException {

        AudioSettings settings =
                new AudioSettings(
                        true,
                        true,
                        0.123456789,
                        0.987654321
                );

        repository.save(settings);

        assertEquals(
                settings,
                repository.load()
        );
    }

    // =====================================================
    // File format
    // =====================================================

    // Test 16

    @Test
    void shouldWriteAllRequiredProperties()
            throws IOException {

        AudioSettings settings =
                new AudioSettings(
                        false,
                        true,
                        0.25,
                        0.8
                );

        repository.save(settings);

        Properties properties =
                new Properties();

        try (Reader reader =
                     Files.newBufferedReader(
                             settingsFile,
                             StandardCharsets.UTF_8
                     )) {

            properties.load(reader);
        }

        assertEquals(
                "1",
                properties.getProperty("version")
        );

        assertEquals(
                "false",
                properties.getProperty("music.enabled")
        );

        assertEquals(
                "true",
                properties.getProperty(
                        "soundEffects.enabled"
                )
        );

        assertEquals(
                "0.25",
                properties.getProperty("music.volume")
        );

        assertEquals(
                "0.8",
                properties.getProperty(
                        "soundEffects.volume"
                )
        );

        assertEquals(
                5,
                properties.size()
        );
    }

    // Test 17

    @Test
    void shouldSupportWhitespaceAndCaseInsensitiveBooleans()
            throws IOException {

        writeSettings("""
                version = 1
                music.enabled = TRUE
                soundEffects.enabled = FALSE
                music.volume = 0.4
                soundEffects.volume = 0.6
                """);

        assertEquals(
                new AudioSettings(
                        true,
                        false,
                        0.4,
                        0.6
                ),
                repository.load()
        );
    }

    // Test 18

    @Test
    void shouldIgnoreUnrecognisedProperties()
            throws IOException {

        writeSettings(
                validSettingsContent()
                        + "future.setting=example\n"
        );

        assertEquals(
                AudioSettings.defaults(),
                repository.load()
        );
    }

    // =====================================================
    // Invalid file handling
    // =====================================================

    // Test 19

    @Test
    void shouldRejectUnsupportedFormatVersions()
            throws IOException {

        for (String version : List.of(
                "0",
                "2",
                "invalid")) {

            writeSettings(
                    validSettingsContent()
                            .replace(
                                    "version=1",
                                    "version=" + version
                            )
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 20

    @Test
    void shouldRejectMissingRequiredProperties()
            throws IOException {

        List<String> requiredLines =
                List.of(
                        "version=1",
                        "music.enabled=true",
                        "soundEffects.enabled=true",
                        "music.volume=0.5",
                        "soundEffects.volume=0.7"
                );

        for (String line : requiredLines) {

            writeSettings(
                    validSettingsContent()
                            .replace(line, "")
            );

            assertThrows(
                    IOException.class,
                    repository::load,
                    "Expected failure for missing: " + line
            );
        }
    }

    // Test 21

    @Test
    void shouldRejectBlankRequiredValues()
            throws IOException {

        writeSettings(
                validSettingsContent()
                        .replace(
                                "music.volume=0.5",
                                "music.volume="
                        )
        );

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 22

    @Test
    void shouldRejectInvalidBooleanValues()
            throws IOException {

        List<String> invalidValues =
                List.of(
                        "yes",
                        "no",
                        "1",
                        "0",
                        "invalid"
                );

        for (String value : invalidValues) {

            writeSettings(
                    validSettingsContent()
                            .replace(
                                    "music.enabled=true",
                                    "music.enabled=" + value
                            )
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );

            writeSettings(
                    validSettingsContent()
                            .replace(
                                    "soundEffects.enabled=true",
                                    "soundEffects.enabled=" + value
                            )
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 23

    @Test
    void shouldRejectInvalidVolumeValues()
            throws IOException {

        List<String> invalidVolumes =
                List.of(
                        "-0.1",
                        "1.1",
                        "NaN",
                        "Infinity",
                        "-Infinity",
                        "invalid"
                );

        for (String volume : invalidVolumes) {

            writeSettings(
                    validSettingsContent()
                            .replace(
                                    "music.volume=0.5",
                                    "music.volume=" + volume
                            )
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );

            writeSettings(
                    validSettingsContent()
                            .replace(
                                    "soundEffects.volume=0.7",
                                    "soundEffects.volume=" + volume
                            )
            );

            assertThrows(
                    IOException.class,
                    repository::load
            );
        }
    }

    // Test 24

    @Test
    void shouldRejectEmptySettingsFile()
            throws IOException {

        writeSettings("");

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 25

    @Test
    void shouldRejectMalformedPropertiesFile()
            throws IOException {

        String malformedContent =
                "version=1\nmusic.enabled="
                        + "\\"
                        + "uZZZZ\n";

        writeSettings(malformedContent);

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 26

    @Test
    void invalidSettingsFileShouldNotBeAutomaticallyOverwritten()
            throws IOException {

        String originalContent =
                "invalid audio settings";

        writeSettings(originalContent);

        assertThrows(
                IOException.class,
                repository::load
        );

        assertEquals(
                originalContent,
                Files.readString(
                        settingsFile,
                        StandardCharsets.UTF_8
                )
        );
    }

    // =====================================================
    // File system and saving failures
    // =====================================================

    // Test 27

    @Test
    void shouldRejectNullSettingsWithoutModifyingFile()
            throws IOException {

        repository.save(
                AudioSettings.defaults()
        );

        String originalContent =
                Files.readString(settingsFile);

        assertThrows(
                NullPointerException.class,
                () -> repository.save(null)
        );

        assertEquals(
                originalContent,
                Files.readString(settingsFile)
        );
    }

    // Test 28

    @Test
    void shouldReportDirectoryInsteadOfSettingsFile()
            throws IOException {

        Files.createDirectories(settingsFile);

        assertThrows(
                IOException.class,
                repository::load
        );
    }

    // Test 29

    @Test
    void shouldReportParentDirectoryCreationFailure()
            throws IOException {

        Path blockingFile =
                tempDirectory.resolve("blocking-file");

        Files.writeString(
                blockingFile,
                "Existing file"
        );

        FileAudioSettingsRepository invalidRepository =
                new FileAudioSettingsRepository(
                        blockingFile.resolve(
                                "audio-settings.properties"
                        )
                );

        assertThrows(
                IOException.class,
                () -> invalidRepository.save(
                        AudioSettings.defaults()
                )
        );

        assertEquals(
                "Existing file",
                Files.readString(blockingFile)
        );
    }

    // Test 30

    @Test
    void successfulSaveShouldRemoveTemporaryFiles()
            throws IOException {

        repository.save(
                AudioSettings.defaults()
        );

        repository.save(
                AudioSettings.defaults()
                        .withMusicVolume(0.3)
        );

        assertEquals(
                0L,
                countTemporaryFiles(tempDirectory)
        );
    }

    // Test 31

    @Test
    void failedSaveShouldRemoveTemporaryFiles()
            throws IOException {

        Files.createDirectories(settingsFile);

        Path existingFile =
                settingsFile.resolve("existing.txt");

        Files.writeString(
                existingFile,
                "Preserve existing content"
        );

        assertThrows(
                IOException.class,
                () -> repository.save(
                        AudioSettings.defaults()
                )
        );

        assertEquals(
                0L,
                countTemporaryFiles(tempDirectory)
        );

        assertEquals(
                "Preserve existing content",
                Files.readString(existingFile)
        );
    }

    // Test 32

    @Test
    void shouldNotModifyLeaderboardRecords()
            throws IOException {

        Path leaderboardFile =
                tempDirectory.resolve("leaderboard.tsv");

        String originalLeaderboard =
                "Existing leaderboard records";

        Files.writeString(
                leaderboardFile,
                originalLeaderboard
        );

        repository.save(
                AudioSettings.defaults()
                        .withMusicEnabled(false)
        );

        repository.load();

        assertEquals(
                originalLeaderboard,
                Files.readString(leaderboardFile)
        );
    }

    // Test 33

    @Test
    void shouldAllowExplicitReplacementOfInvalidSettings()
            throws IOException {

        writeSettings("Invalid content");

        assertThrows(
                IOException.class,
                repository::load
        );

        AudioSettings replacement =
                AudioSettings.defaults();

        repository.save(replacement);

        assertEquals(
                replacement,
                repository.load()
        );
    }

    // Test 34

    @Test
    void shouldLoadLatestSettingsAfterExternalUpdate()
            throws IOException {

        repository.save(
                AudioSettings.defaults()
        );

        FileAudioSettingsRepository secondRepository =
                new FileAudioSettingsRepository(
                        settingsFile
                );

        AudioSettings updated =
                new AudioSettings(
                        true,
                        false,
                        0.15,
                        0.25
                );

        secondRepository.save(updated);

        assertEquals(
                updated,
                repository.load()
        );
    }
}
