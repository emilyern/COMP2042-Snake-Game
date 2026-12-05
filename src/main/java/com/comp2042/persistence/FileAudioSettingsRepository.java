
package com.comp2042.persistence;

import com.comp2042.audio.AudioSettings;

import java.io.IOException;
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
 * F10 - File-based persistence for audio preferences.
 *
 * Missing settings files use the default configuration.
 * Invalid files are reported without automatically
 * overwriting the original contents.
 */
public final class FileAudioSettingsRepository
        implements AudioSettingsRepository {

    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    private static final String FILE_NAME =
            "audio-settings.properties";

    private static final String VERSION_KEY =
            "version";

    private static final String FORMAT_VERSION =
            "1";

    private static final String MUSIC_ENABLED_KEY =
            "music.enabled";

    private static final String EFFECTS_ENABLED_KEY =
            "soundEffects.enabled";

    private static final String MUSIC_VOLUME_KEY =
            "music.volume";

    private static final String EFFECTS_VOLUME_KEY =
            "soundEffects.volume";

    private final Path filePath;

    // =====================================================
    // Constructors
    // =====================================================

    public FileAudioSettingsRepository() {

        this(defaultFilePath());
    }

    public FileAudioSettingsRepository(Path filePath) {

        this.filePath =
                Objects.requireNonNull(
                                filePath,
                                "Audio settings file path must not be null"
                        )
                        .toAbsolutePath()
                        .normalize();

        if (this.filePath.getFileName() == null) {

            throw new IllegalArgumentException(
                    "Audio settings path must identify a file"
            );
        }
    }

    private static Path defaultFilePath() {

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
    // Load audio settings
    // =====================================================

    @Override
    public AudioSettings load() throws IOException {

        Properties properties =
                new Properties();

        try (Reader reader =
                     Files.newBufferedReader(
                             filePath,
                             StandardCharsets.UTF_8
                     )) {

            properties.load(reader);

        } catch (NoSuchFileException exception) {

            // First application launch.
            // Do not create a file until settings are saved.

            return AudioSettings.defaults();

        } catch (IllegalArgumentException exception) {

            throw new IOException(
                    "Invalid audio settings file: " + filePath,
                    exception
            );
        }

        return parseSettings(properties);
    }

    private AudioSettings parseSettings(
            Properties properties) throws IOException {

        String version =
                requireProperty(
                        properties,
                        VERSION_KEY
                );

        if (!FORMAT_VERSION.equals(version)) {

            throw new IOException(
                    "Unsupported audio settings version: "
                            + version
            );
        }

        try {

            boolean musicEnabled =
                    parseBoolean(
                            properties,
                            MUSIC_ENABLED_KEY
                    );

            boolean effectsEnabled =
                    parseBoolean(
                            properties,
                            EFFECTS_ENABLED_KEY
                    );

            double musicVolume =
                    parseVolume(
                            properties,
                            MUSIC_VOLUME_KEY
                    );

            double effectsVolume =
                    parseVolume(
                            properties,
                            EFFECTS_VOLUME_KEY
                    );

            // AudioSettings validates the volume ranges
            // and rejects NaN and infinite values.

            return new AudioSettings(

                    musicEnabled,

                    effectsEnabled,

                    musicVolume,

                    effectsVolume
            );

        } catch (IllegalArgumentException exception) {

            throw new IOException(
                    "Invalid audio settings values: "
                            + filePath,
                    exception
            );
        }
    }

    // =====================================================
    // Property validation
    // =====================================================

    private static String requireProperty(
            Properties properties,
            String key) throws IOException {

        String value =
                properties.getProperty(key);

        if (value == null || value.isBlank()) {

            throw new IOException(
                    "Missing audio settings property: "
                            + key
            );
        }

        return value.strip();
    }

    private static boolean parseBoolean(
            Properties properties,
            String key) throws IOException {

        String value =
                requireProperty(properties, key);

        if ("true".equalsIgnoreCase(value)) {

            return true;
        }

        if ("false".equalsIgnoreCase(value)) {

            return false;
        }

        throw new IOException(
                "Invalid boolean value for " + key
        );
    }

    private static double parseVolume(
            Properties properties,
            String key) throws IOException {

        String value =
                requireProperty(properties, key);

        return Double.parseDouble(value);
    }

    // =====================================================
    // Save audio settings
    // =====================================================

    @Override
    public void save(
            AudioSettings settings) throws IOException {

        Objects.requireNonNull(
                settings,
                "Audio settings must not be null"
        );

        Properties properties =
                createProperties(settings);

        Path parent =
                filePath.getParent();

        Files.createDirectories(parent);

        // Write to a temporary file first.
        // The existing settings file is not replaced
        // until the new contents have been written.

        Path temporaryFile =
                Files.createTempFile(
                        parent,
                        "audio-settings-",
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
                        "Advanced Snake - Audio Settings"
                );
            }

            replaceSettingsFile(temporaryFile);

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    private static Properties createProperties(
            AudioSettings settings) {

        Properties properties =
                new Properties();

        properties.setProperty(
                VERSION_KEY,
                FORMAT_VERSION
        );

        properties.setProperty(
                MUSIC_ENABLED_KEY,
                Boolean.toString(
                        settings.musicEnabled()
                )
        );

        properties.setProperty(
                EFFECTS_ENABLED_KEY,
                Boolean.toString(
                        settings.soundEffectsEnabled()
                )
        );

        properties.setProperty(
                MUSIC_VOLUME_KEY,
                Double.toString(
                        settings.musicVolume()
                )
        );

        properties.setProperty(
                EFFECTS_VOLUME_KEY,
                Double.toString(
                        settings.soundEffectsVolume()
                )
        );

        return properties;
    }

    private void replaceSettingsFile(
            Path temporaryFile) throws IOException {

        try {

            Files.move(

                    temporaryFile,

                    filePath,

                    StandardCopyOption.ATOMIC_MOVE,

                    StandardCopyOption.REPLACE_EXISTING
            );

        } catch (AtomicMoveNotSupportedException exception) {

            // Fallback for file systems that do not
            // support atomic file replacement.

            Files.move(

                    temporaryFile,

                    filePath,

                    StandardCopyOption.REPLACE_EXISTING
            );
        }
    }
}
