
package com.comp2042.audio;

import java.util.ArrayList;
import java.util.List;

/**
 * F10 - Deterministic audio service for testing.
 *
 * Records playback operations without using speakers,
 * native media libraries or JavaFX audio resources.
 */
final class FakeAudioService implements AudioService {

    record EffectPlayback(
            SoundEffect effect,
            double volume) {
    }

    record MusicPlayback(
            MusicTrack track,
            double volume) {
    }

    private final List<EffectPlayback> effectHistory =
            new ArrayList<>();

    private final List<MusicPlayback> musicHistory =
            new ArrayList<>();

    private final List<Double> volumeHistory =
            new ArrayList<>();

    private final List<String> operationHistory =
            new ArrayList<>();

    private int pauseCount;

    private int resumeCount;

    private int stopMusicCount;

    private int stopEffectsCount;

    private int closeCount;

    private MusicTrack currentTrack;

    private double currentVolume;

    private boolean paused;

    private boolean closed;

    @Override
    public void playEffect(
            SoundEffect effect,
            double volume) {

        effectHistory.add(
                new EffectPlayback(effect, volume)
        );

        operationHistory.add(
                "effect:" + effect.name()
        );
    }

    @Override
    public void playMusic(
            MusicTrack track,
            double volume) {

        musicHistory.add(
                new MusicPlayback(track, volume)
        );

        currentTrack = track;

        currentVolume = volume;

        paused = false;

        operationHistory.add(
                "music:" + track.name()
        );
    }

    @Override
    public void pauseMusic() {

        pauseCount++;

        paused = true;

        operationHistory.add("pause");
    }

    @Override
    public void resumeMusic() {

        resumeCount++;

        paused = false;

        operationHistory.add("resume");
    }

    @Override
    public void stopMusic() {

        stopMusicCount++;

        currentTrack = null;

        paused = false;

        operationHistory.add("stopMusic");
    }

    @Override
    public void setMusicVolume(double volume) {

        currentVolume = volume;

        volumeHistory.add(volume);

        operationHistory.add("volume");
    }

    @Override
    public void stopEffects() {

        stopEffectsCount++;

        operationHistory.add("stopEffects");
    }

    @Override
    public void close() {

        closeCount++;

        currentTrack = null;

        paused = false;

        closed = true;

        operationHistory.add("close");
    }

    // =====================================================
    // Recorded playback operations
    // =====================================================

    List<EffectPlayback> getEffectHistory() {

        return List.copyOf(effectHistory);
    }

    List<MusicPlayback> getMusicHistory() {

        return List.copyOf(musicHistory);
    }

    List<Double> getVolumeHistory() {

        return List.copyOf(volumeHistory);
    }

    List<String> getOperationHistory() {

        return List.copyOf(operationHistory);
    }

    int getPauseCount() {

        return pauseCount;
    }

    int getResumeCount() {

        return resumeCount;
    }

    int getStopMusicCount() {

        return stopMusicCount;
    }

    int getStopEffectsCount() {

        return stopEffectsCount;
    }

    int getCloseCount() {

        return closeCount;
    }

    MusicTrack getCurrentTrack() {

        return currentTrack;
    }

    double getCurrentVolume() {

        return currentVolume;
    }

    boolean isPaused() {

        return paused;
    }

    boolean isClosed() {

        return closed;
    }
}
