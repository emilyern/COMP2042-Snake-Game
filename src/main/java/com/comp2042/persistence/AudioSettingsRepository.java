
package com.comp2042.persistence;

import com.comp2042.audio.AudioSettings;

import java.io.IOException;

/**
 * F10 - Persistent audio settings abstraction.
 */
public interface AudioSettingsRepository {

    AudioSettings load() throws IOException;

    void save(AudioSettings settings) throws IOException;
}
