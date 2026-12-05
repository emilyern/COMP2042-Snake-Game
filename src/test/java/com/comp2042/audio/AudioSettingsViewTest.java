
package com.comp2042.audio;

import com.comp2042.persistence.AudioSettingsRepository;
import com.comp2042.persistence.FileAudioSettingsRepository;

import com.comp2042.util.FxTestSupport;
import com.comp2042.view.AudioSettingsView;

import javafx.scene.Node;
import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class AudioSettingsViewTest {

    @TempDir
    Path tempDirectory;

    private FakeAudioService service;

    private MemoryRepository repository;

    private ApplicationAudio audio;

    private AudioSettingsView view;

    private Scene scene;

    private AtomicInteger backCount;

    // =====================================================
    // In-memory settings repository
    // =====================================================

    private static final class MemoryRepository
            implements AudioSettingsRepository {

        private AudioSettings settings =
                AudioSettings.defaults();

        private int saveCount;

        private boolean failSave;

        @Override
        public AudioSettings load() {

            return settings;
        }

        @Override
        public void save(
                AudioSettings settings)
                throws IOException {

            if (failSave) {

                throw new IOException(
                        "Simulated settings save failure"
                );
            }

            this.settings = settings;

            saveCount++;
        }
    }

    // =====================================================
    // JavaFX test setup
    // =====================================================

    @BeforeAll
    static void initialiseJavaFX()
            throws Exception {

        FxTestSupport.startToolkit();
    }

    @BeforeEach
    void setUp() throws Exception {

        FxTestSupport.runAndWait(() -> {

            service = new FakeAudioService();

            repository = new MemoryRepository();

            audio = new ApplicationAudio(
                    service,
                    repository
            );

            backCount = new AtomicInteger();

            view = new AudioSettingsView(
                    audio,
                    backCount::incrementAndGet
            );

            scene = view.createScene();

            scene.getRoot().applyCss();

            scene.getRoot().layout();
        });
    }

    @AfterEach
    void tearDown() throws Exception {

        FxTestSupport.runAndWait(() -> {

            if (audio != null) {

                audio.close();
            }
        });
    }

    // =====================================================
    // Control lookup helpers
    // =====================================================

    private <T extends Node> T findControl(
            String id,
            Class<T> type) {

        Node node =
                scene.getRoot().lookup("#" + id);

        assertNotNull(
                node,
                "Missing control: " + id
        );

        assertTrue(
                type.isInstance(node),
                "Incorrect control type: " + id
        );

        return type.cast(node);
    }

    private CheckBox musicEnabled() {

        return findControl(
                "music-enabled",
                CheckBox.class
        );
    }

    private CheckBox effectsEnabled() {

        return findControl(
                "sound-effects-enabled",
                CheckBox.class
        );
    }

    private Slider musicVolume() {

        return findControl(
                "music-volume-slider",
                Slider.class
        );
    }

    private Slider effectsVolume() {

        return findControl(
                "sound-effects-volume-slider",
                Slider.class
        );
    }

    private Button saveButton() {

        return findControl(
                "audio-save-button",
                Button.class
        );
    }

    private Button restoreButton() {

        return findControl(
                "audio-restore-defaults-button",
                Button.class
        );
    }

    private Button backButton() {

        return findControl(
                "audio-back-button",
                Button.class
        );
    }

    private Label statusLabel() {

        return findControl(
                "audio-settings-status",
                Label.class
        );
    }

    private String statusText() {

        return statusLabel().getText();
    }

    // =====================================================
    // Scene construction
    // =====================================================

    // Test 1

    @Test
    void shouldCreateStandardSizedSettingsScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertEquals(
                    760.0,
                    scene.getWidth(),
                    0.01
            );

            assertEquals(
                    700.0,
                    scene.getHeight(),
                    0.01
            );

            assertEquals(
                    "audio-settings-root",
                    scene.getRoot().getId()
            );

            assertTrue(
                    scene.getStylesheets()
                            .stream()
                            .anyMatch(path ->
                                    path.endsWith(
                                            "audio-settings.css"
                                    )
                            )
            );

            assertSame(
                    scene,
                    view.createScene()
            );
        });
    }

    // Test 2

    @Test
    void shouldDisplayAllRequiredControls()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertNotNull(musicEnabled());

            assertNotNull(effectsEnabled());

            assertNotNull(musicVolume());

            assertNotNull(effectsVolume());

            assertNotNull(saveButton());

            assertNotNull(restoreButton());

            assertNotNull(backButton());

            assertNotNull(statusLabel());

            assertNotNull(
                    findControl(
                            "music-volume-percentage",
                            Label.class
                    )
            );

            assertNotNull(
                    findControl(
                            "sound-effects-volume-percentage",
                            Label.class
                    )
            );
        });
    }

    // =====================================================
    // Initial settings
    // =====================================================

    // Test 3

    @Test
    void defaultControlsShouldMatchAudioDefaults()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertTrue(
                    musicEnabled().isSelected()
            );

            assertTrue(
                    effectsEnabled().isSelected()
            );

            assertEquals(
                    0.5,
                    musicVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    0.7,
                    effectsVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    0.0,
                    musicVolume().getMin()
            );

            assertEquals(
                    1.0,
                    musicVolume().getMax()
            );

            assertEquals(
                    0.0,
                    effectsVolume().getMin()
            );

            assertEquals(
                    1.0,
                    effectsVolume().getMax()
            );
        });
    }

    // Test 4

    @Test
    void controlsShouldReflectPreviouslySavedSettings()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            AudioSettings saved =
                    new AudioSettings(
                            false,
                            true,
                            0.25,
                            0.85
                    );

            assertDoesNotThrow(
                    () -> audio.saveSettings(saved)
            );

            view = new AudioSettingsView(
                    audio,
                    backCount::incrementAndGet
            );

            scene = view.createScene();

            scene.getRoot().applyCss();

            assertFalse(
                    musicEnabled().isSelected()
            );

            assertTrue(
                    effectsEnabled().isSelected()
            );

            assertEquals(
                    0.25,
                    musicVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    0.85,
                    effectsVolume().getValue(),
                    0.0001
            );

            assertTrue(musicVolume().isDisabled());

            assertFalse(effectsVolume().isDisabled());
        });
    }

    // =====================================================
    // Audio control interaction
    // =====================================================

    // Test 5

    @Test
    void musicToggleShouldDisableOnlyMusicSlider()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.35);

            musicEnabled().setSelected(false);

            assertTrue(
                    musicVolume().isDisabled()
            );

            assertFalse(
                    effectsVolume().isDisabled()
            );

            assertEquals(
                    0.35,
                    musicVolume().getValue(),
                    0.0001
            );

            musicEnabled().setSelected(true);

            assertFalse(
                    musicVolume().isDisabled()
            );

            assertEquals(
                    0.35,
                    musicVolume().getValue(),
                    0.0001
            );
        });
    }

    // Test 6

    @Test
    void effectsToggleShouldDisableOnlyEffectsSlider()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            effectsVolume().setValue(0.9);

            effectsEnabled().setSelected(false);

            assertTrue(
                    effectsVolume().isDisabled()
            );

            assertFalse(
                    musicVolume().isDisabled()
            );

            assertEquals(
                    0.9,
                    effectsVolume().getValue(),
                    0.0001
            );

            effectsEnabled().setSelected(true);

            assertFalse(
                    effectsVolume().isDisabled()
            );

            assertEquals(
                    0.9,
                    effectsVolume().getValue(),
                    0.0001
            );
        });
    }

    // Test 7

    @Test
    void volumeLabelsShouldUpdateImmediately()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Label musicPercentage =
                    findControl(
                            "music-volume-percentage",
                            Label.class
                    );

            Label effectsPercentage =
                    findControl(
                            "sound-effects-volume-percentage",
                            Label.class
                    );

            assertEquals(
                    "50%",
                    musicPercentage.getText()
            );

            assertEquals(
                    "70%",
                    effectsPercentage.getText()
            );

            musicVolume().setValue(0.25);

            effectsVolume().setValue(0.95);

            assertEquals(
                    "25%",
                    musicPercentage.getText()
            );

            assertEquals(
                    "95%",
                    effectsPercentage.getText()
            );

            musicVolume().setValue(0.0);

            effectsVolume().setValue(1.0);

            assertEquals(
                    "0%",
                    musicPercentage.getText()
            );

            assertEquals(
                    "100%",
                    effectsPercentage.getText()
            );
        });
    }

    // Test 8

    @Test
    void editingControlsShouldNotApplyUnsavedChanges()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            AudioSettings original =
                    audio.getSettings();

            musicEnabled().setSelected(false);

            effectsEnabled().setSelected(false);

            musicVolume().setValue(0.3);

            effectsVolume().setValue(0.4);

            assertEquals(
                    original,
                    audio.getSettings()
            );

            assertEquals(
                    original,
                    repository.settings
            );

            assertEquals(
                    0,
                    repository.saveCount
            );

            assertTrue(
                    statusText().contains("Unsaved changes")
            );
        });
    }

    // =====================================================
    // Saving preferences
    // =====================================================

    // Test 9

    @Test
    void saveButtonShouldPersistAndApplySettings()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.25);

            effectsVolume().setValue(0.8);

            effectsEnabled().setSelected(false);

            saveButton().fire();

            AudioSettings expected =
                    new AudioSettings(
                            true,
                            false,
                            0.25,
                            0.8
                    );

            assertEquals(
                    expected,
                    audio.getSettings()
            );

            assertEquals(
                    expected,
                    repository.settings
            );

            assertEquals(
                    1,
                    repository.saveCount
            );

            assertTrue(
                    statusText().contains(
                            "saved successfully"
                    )
            );

            assertEquals(
                    0,
                    backCount.get()
            );
        });
    }

    // Test 10

    @Test
    void savingDisabledAudioShouldPreserveSelectedVolumes()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.6);

            effectsVolume().setValue(0.9);

            musicEnabled().setSelected(false);

            effectsEnabled().setSelected(false);

            saveButton().fire();

            AudioSettings saved =
                    audio.getSettings();

            assertFalse(saved.musicEnabled());

            assertFalse(saved.soundEffectsEnabled());

            assertEquals(
                    0.6,
                    saved.musicVolume(),
                    0.0001
            );

            assertEquals(
                    0.9,
                    saved.soundEffectsVolume(),
                    0.0001
            );

            assertEquals(
                    0.0,
                    saved.effectiveMusicVolume()
            );

            assertEquals(
                    0.0,
                    saved.effectiveSoundEffectsVolume()
            );
        });
    }

    // =====================================================
    // Restore defaults
    // =====================================================

    // Test 11

    @Test
    void restoringDefaultsShouldNotAutomaticallySave()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.3);

            effectsVolume().setValue(0.9);

            musicEnabled().setSelected(false);

            saveButton().fire();

            AudioSettings saved =
                    audio.getSettings();

            restoreButton().fire();

            assertTrue(
                    musicEnabled().isSelected()
            );

            assertTrue(
                    effectsEnabled().isSelected()
            );

            assertEquals(
                    0.5,
                    musicVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    0.7,
                    effectsVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    saved,
                    audio.getSettings()
            );

            assertEquals(
                    saved,
                    repository.settings
            );

            assertEquals(
                    1,
                    repository.saveCount
            );

            assertTrue(
                    statusText().contains("Defaults restored")
            );
        });
    }

    // Test 12

    @Test
    void savingRestoredDefaultsShouldReplacePreviousSettings()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.2);

            effectsVolume().setValue(0.3);

            musicEnabled().setSelected(false);

            effectsEnabled().setSelected(false);

            saveButton().fire();

            restoreButton().fire();

            saveButton().fire();

            assertEquals(
                    AudioSettings.defaults(),
                    audio.getSettings()
            );

            assertEquals(
                    AudioSettings.defaults(),
                    repository.settings
            );

            assertEquals(
                    2,
                    repository.saveCount
            );
        });
    }

    // =====================================================
    // Menu navigation
    // =====================================================

    // Test 13

    @Test
    void backButtonShouldDiscardUnsavedChanges()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            AudioSettings original =
                    audio.getSettings();

            musicEnabled().setSelected(false);

            effectsVolume().setValue(0.2);

            backButton().fire();

            assertEquals(
                    1,
                    backCount.get()
            );

            assertEquals(
                    original,
                    audio.getSettings()
            );

            assertEquals(
                    original,
                    repository.settings
            );

            assertEquals(
                    0,
                    repository.saveCount
            );

            assertTrue(
                    musicEnabled().isSelected()
            );

            assertEquals(
                    0.7,
                    effectsVolume().getValue(),
                    0.0001
            );
        });
    }

    // Test 14

    @Test
    void escapeShouldReturnToMenuWithoutSaving()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.1);

            KeyEvent escape =
                    new KeyEvent(
                            KeyEvent.KEY_PRESSED,
                            "",
                            "",
                            KeyCode.ESCAPE,
                            false,
                            false,
                            false,
                            false
                    );

            scene.getOnKeyPressed().handle(escape);

            assertTrue(
                    escape.isConsumed()
            );

            assertEquals(
                    1,
                    backCount.get()
            );

            assertEquals(
                    0,
                    repository.saveCount
            );

            assertEquals(
                    AudioSettings.defaults(),
                    audio.getSettings()
            );
        });
    }

    // =====================================================
    // Persistence failure handling
    // =====================================================

    // Test 15

    @Test
    void failedSaveShouldDisplayErrorAndPreserveSettings()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            repository.failSave = true;

            AudioSettings original =
                    audio.getSettings();

            musicVolume().setValue(0.2);

            musicEnabled().setSelected(false);

            assertDoesNotThrow(
                    () -> saveButton().fire()
            );

            assertEquals(
                    original,
                    audio.getSettings()
            );

            assertEquals(
                    original,
                    repository.settings
            );

            assertEquals(
                    0,
                    repository.saveCount
            );

            assertTrue(
                    statusText().contains(
                            "Unable to save"
                    )
            );

            assertTrue(
                    statusLabel()
                            .getStyleClass()
                            .contains("settings-error")
            );

            assertEquals(
                    0,
                    backCount.get()
            );
        });
    }

    // Test 16

    @Test
    void successfulRetryShouldClearSaveError()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.35);

            repository.failSave = true;

            saveButton().fire();

            assertTrue(
                    statusText().contains(
                            "Unable to save"
                    )
            );

            repository.failSave = false;

            saveButton().fire();

            assertEquals(
                    0.35,
                    audio.getSettings().musicVolume(),
                    0.0001
            );

            assertEquals(
                    1,
                    repository.saveCount
            );

            assertFalse(
                    statusLabel()
                            .getStyleClass()
                            .contains("settings-error")
            );

            assertTrue(
                    statusText().contains(
                            "saved successfully"
                    )
            );
        });
    }

    // =====================================================
    // Reopening settings
    // =====================================================

    // Test 17

    @Test
    void reopeningSettingsShouldDisplaySavedPreferences()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            musicVolume().setValue(0.4);

            effectsVolume().setValue(0.8);

            effectsEnabled().setSelected(false);

            saveButton().fire();

            backButton().fire();

            view =
                    new AudioSettingsView(
                            audio,
                            backCount::incrementAndGet
                    );

            scene =
                    view.createScene();

            scene.getRoot().applyCss();

            assertEquals(
                    0.4,
                    musicVolume().getValue(),
                    0.0001
            );

            assertEquals(
                    0.8,
                    effectsVolume().getValue(),
                    0.0001
            );

            assertFalse(
                    effectsEnabled().isSelected()
            );

            assertTrue(
                    effectsVolume().isDisabled()
            );

            assertEquals(
                    1,
                    repository.saveCount
            );
        });
    }

    // =====================================================
    // Actual audio management integration
    // =====================================================

    // Test 18

    @Test
    void savingMusicVolumeShouldUpdateActiveMusic()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            audio.showMenu();

            musicVolume().setValue(0.25);

            // Existing music is unchanged until saving.

            assertEquals(
                    0.5,
                    service.getCurrentVolume(),
                    0.0001
            );

            saveButton().fire();

            assertEquals(
                    0.25,
                    service.getCurrentVolume(),
                    0.0001
            );

            assertEquals(
                    1,
                    service.getMusicHistory().size()
            );

            assertEquals(
                    MusicTrack.MAIN_MENU,
                    service.getCurrentTrack()
            );

            // Disable music without leaving the page.

            musicEnabled().setSelected(false);

            saveButton().fire();

            assertNull(
                    service.getCurrentTrack()
            );

            assertEquals(
                    1,
                    service.getStopMusicCount()
            );

            musicEnabled().setSelected(true);

            saveButton().fire();

            assertEquals(
                    MusicTrack.MAIN_MENU,
                    service.getCurrentTrack()
            );

            assertEquals(
                    0.25,
                    service.getCurrentVolume(),
                    0.0001
            );
        });
    }

    // Test 19

    @Test
    void savingSoundEffectsPreferenceShouldControlPlayback()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            effectsVolume().setValue(0.3);

            effectsEnabled().setSelected(false);

            saveButton().fire();

            audio.playMenuClick();

            assertTrue(
                    service.getEffectHistory().isEmpty()
            );

            effectsEnabled().setSelected(true);

            saveButton().fire();

            audio.playMenuClick();

            assertEquals(
                    1,
                    service.getEffectHistory().size()
            );

            assertEquals(
                    SoundEffect.MENU_CLICK,
                    service.getEffectHistory()
                            .getFirst()
                            .effect()
            );

            assertEquals(
                    0.3,
                    service.getEffectHistory()
                            .getFirst()
                            .volume(),
                    0.0001
            );
        });
    }

    // =====================================================
    // Constructor validation
    // =====================================================

    // Test 20

    @Test
    void shouldRejectNullDependencies()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            assertThrows(
                    NullPointerException.class,
                    () -> new AudioSettingsView(
                            null,
                            () -> {}
                    )
            );

            assertThrows(
                    NullPointerException.class,
                    () -> new AudioSettingsView(
                            audio,
                            null
                    )
            );
        });
    }

    // =====================================================
    // File persistence integration
    // =====================================================

    // Test 21

    @Test
    void savedSettingsShouldSurviveApplicationRestart()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Path settingsPath =
                    tempDirectory.resolve(
                            "audio-settings.properties"
                    );

            AudioSettings expected =
                    new AudioSettings(
                            false,
                            true,
                            0.25,
                            0.85
                    );

            try (ApplicationAudio firstApplication =
                         new ApplicationAudio(
                                 new FakeAudioService(),
                                 new FileAudioSettingsRepository(
                                         settingsPath
                                 )
                         )) {

                view =
                        new AudioSettingsView(
                                firstApplication,
                                () -> {}
                        );

                scene =
                        view.createScene();

                scene.getRoot().applyCss();

                musicVolume().setValue(0.25);

                effectsVolume().setValue(0.85);

                musicEnabled().setSelected(false);

                saveButton().fire();

                assertEquals(
                        expected,
                        firstApplication.getSettings()
                );

                assertTrue(
                        Files.isRegularFile(settingsPath)
                );
            }

            try (ApplicationAudio reopenedApplication =
                         new ApplicationAudio(
                                 new FakeAudioService(),
                                 new FileAudioSettingsRepository(
                                         settingsPath
                                 )
                         )) {

                view =
                        new AudioSettingsView(
                                reopenedApplication,
                                () -> {}
                        );

                scene =
                        view.createScene();

                scene.getRoot().applyCss();

                assertEquals(
                        expected,
                        reopenedApplication.getSettings()
                );

                assertFalse(
                        musicEnabled().isSelected()
                );

                assertTrue(
                        effectsEnabled().isSelected()
                );

                assertEquals(
                        0.25,
                        musicVolume().getValue(),
                        0.0001
                );

                assertEquals(
                        0.85,
                        effectsVolume().getValue(),
                        0.0001
                );
            }
        });
    }
}
