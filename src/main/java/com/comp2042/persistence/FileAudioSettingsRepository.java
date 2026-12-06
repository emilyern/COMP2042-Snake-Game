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
 * <p>Stores background music and sound effect preferences
 * using a versioned UTF-8 properties file.</p>
 *
 * <p>Missing settings files use the default configuration.
 * Invalid files are reported without automatically
 * overwriting the original contents.</p>
 *
 * <p>Loaded settings are validated before being returned.
 * Boolean properties must contain recognised Boolean values,
 * while volume validation is delegated to {@link AudioSettings}.</p>
 *
 * <p>Saving uses a temporary file before replacing the
 * destination file. Atomic replacement is attempted
 * where supported by the underlying file system.</p>
 *
 * @see AudioSettings
 * @see AudioSettingsRepository
 */
public final class FileAudioSettingsRepository
        implements AudioSettingsRepository {

    /** Application storage directory within the user's home directory. */
    private static final String DIRECTORY_NAME =
            ".advanced-snake";

    /** Filename used for persistent audio preferences. */
    private static final String FILE_NAME =
            "audio-settings.properties";

    /** Property identifying the stored file format version. */
    private static final String VERSION_KEY =
            "version";

    /** Supported audio settings file format version. */
    private static final String FORMAT_VERSION =
            "1";

    /** Property identifying whether background music is enabled. */
    private static final String MUSIC_ENABLED_KEY =
            "music.enabled";

    /** Property identifying whether sound effects are enabled. */
    private static final String EFFECTS_ENABLED_KEY =
            "soundEffects.enabled";

    /** Property containing the background music volume. */
    private static final String MUSIC_VOLUME_KEY =
            "music.volume";

    /** Property containing the sound effects volume. */
    private static final String EFFECTS_VOLUME_KEY =
            "soundEffects.volume";

    /** Absolute and normalised audio settings file path. */
    private final Path filePath;

    // =====================================================
    // Constructors
    // =====================================================

    /**
     * Creates a repository using the default storage location.
     *
     * <p>The settings file is located within the application's
     * storage directory in the user's home directory.</p>
     */
    public FileAudioSettingsRepository() {

        this(defaultFilePath());
    }

    /**
     * Creates a repository using a specified settings file path.
     *
     * <p>The supplied path is converted into an absolute
     * and normalised representation.</p>
     *
     * <p>Providing a custom path supports isolated testing
     * without modifying the player's actual preferences.</p>
     *
     * @param filePath the path of the audio settings file
     * @throws NullPointerException if the path is null
     * @throws IllegalArgumentException if the normalised
     *         path does not identify a filename
     */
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

    /**
     * Resolves the default audio settings file location.
     *
     * @return the audio settings path within the user's home directory
     */
    private static Path defaultFilePath() {

        return Path.of(
                System.getProperty("user.home"),
                DIRECTORY_NAME,
                FILE_NAME
        );
    }

    /**
     * Returns the configured audio settings file path.
     *
     * @return the absolute and normalised file path
     */
    public Path getFilePath() {

        return filePath;
    }

    // =====================================================
    // Load audio settings
    // =====================================================

    /**
     * Loads and validates persisted audio preferences.
     *
     * <p>The file is read using UTF-8 encoding and parsed
     * using the Java properties format.</p>
     *
     * <p>A missing file returns the default audio settings
     * without creating a new file.</p>
     *
     * <p>Invalid properties and unsupported format versions
     * are reported as input/output failures. The original
     * settings file remains unchanged.</p>
     *
     * @return the loaded audio preferences, or default settings
     *         when the file does not exist
     * @throws IOException if the settings cannot be read
     *         or contain invalid data
     */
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

    /**
     * Reconstructs audio preferences from loaded properties.
     *
     * <p>Validates the stored format version before reading
     * the music and sound effect preferences.</p>
     *
     * <p>The reconstructed {@link AudioSettings} value
     * validates that both volumes are finite and within
     * their permitted range.</p>
     *
     * <p>Invalid numerical values and model validation
     * failures are converted into input/output exceptions.</p>
     *
     * @param properties the properties loaded from storage
     * @return the validated audio settings
     * @throws IOException if a required property is missing,
     *         the version is unsupported or a value is invalid
     */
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

    /**
     * Retrieves a required non-blank property.
     *
     * <p>Leading and trailing whitespace are removed
     * before the property value is returned.</p>
     *
     * @param properties the loaded properties
     * @param key the required property name
     * @return the stripped property value
     * @throws IOException if the property is missing or blank
     */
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

    /**
     * Parses a required Boolean property.
     *
     * <p>Only the values true and false are accepted,
     * using case-insensitive comparison.</p>
     *
     * <p>Unrecognised values are rejected rather than
     * silently interpreted as false.</p>
     *
     * @param properties the loaded properties
     * @param key the Boolean property name
     * @return the parsed Boolean value
     * @throws IOException if the property is missing,
     *         blank or contains an invalid Boolean value
     */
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

    /**
     * Parses a required numerical volume property.
     *
     * <p>This method converts the stored text into a
     * double. Volume range and finiteness validation
     * are performed separately by {@link AudioSettings}.</p>
     *
     * @param properties the loaded properties
     * @param key the volume property name
     * @return the parsed numerical volume
     * @throws IOException if the property is missing or blank
     * @throws NumberFormatException if the property
     *         cannot be parsed as a double
     */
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

    /**
     * Persists the supplied audio preferences.
     *
     * <p>Converts the settings into versioned properties
     * and creates the destination directory when necessary.</p>
     *
     * <p>The properties are first written to a temporary
     * UTF-8 file in the destination directory.</p>
     *
     * <p>The existing settings file is replaced only after
     * writing the temporary file has completed successfully.</p>
     *
     * <p>Any remaining temporary file is removed in
     * a finally block.</p>
     *
     * @param settings the audio preferences to persist
     * @throws NullPointerException if the settings are null
     * @throws IOException if directory creation, writing,
     *         file replacement or temporary-file cleanup fails
     */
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

    /**
     * Converts audio preferences into their persistent representation.
     *
     * <p>Includes the supported format version, both
     * audio enablement flags and both volume values.</p>
     *
     * <p>Boolean and numerical values are converted
     * into their standard string representations.</p>
     *
     * @param settings the audio preferences to serialise
     * @return the properties representing the supplied settings
     */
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

    /**
     * Replaces the destination audio settings file.
     *
     * <p>Attempts atomic movement of the fully written
     * temporary file to the configured destination.</p>
     *
     * <p>When atomic movement is unsupported, ordinary
     * file replacement is used as a compatibility fallback.
     * This fallback does not guarantee atomic replacement.</p>
     *
     * @param temporaryFile the fully written temporary settings file
     * @throws IOException if the file cannot be replaced
     */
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