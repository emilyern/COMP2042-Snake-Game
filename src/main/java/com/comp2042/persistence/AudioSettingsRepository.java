package com.comp2042.persistence;

import com.comp2042.audio.AudioSettings;

import java.io.IOException;

/**
 * F10 - Persistent audio settings abstraction.
 *
 * <p>Defines the storage operations required to retain
 * audio preferences between application sessions.</p>
 *
 * <p>Separates audio preference management from the
 * underlying persistence mechanism, allowing alternative
 * implementations to be supplied without changing
 * the audio settings model.</p>
 *
 * @see AudioSettings
 * @see FileAudioSettingsRepository
 */
public interface AudioSettingsRepository {

    /**
     * Loads the stored audio preferences.
     *
     * @return the loaded audio settings, or default settings
     *         when no saved preferences exist
     * @throws IOException if the settings cannot be loaded
     */
    AudioSettings load() throws IOException;

    /**
     * Persists the supplied audio preferences.
     *
     * @param settings the audio preferences to save
     * @throws IOException if the settings cannot be saved
     */
    void save(AudioSettings settings) throws IOException;
}