
package com.comp2042.view;

import com.comp2042.audio.ApplicationAudio;
import com.comp2042.audio.AudioSettings;

import com.comp2042.model.GameConfig;

import com.comp2042.util.GameLogger;
import com.comp2042.util.ResourceLoader;

import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;

import javafx.scene.input.KeyCode;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F10 - User interface for persistent audio preferences.
 *
 * Changes are applied only after the player explicitly
 * saves the configuration.
 */
public final class AudioSettingsView {

    private static final Logger LOGGER =
            GameLogger.getLogger(AudioSettingsView.class);

    private static final String STYLESHEET =
            "/css/audio-settings.css";

    private static final double WIDTH = 760.0;

    private static final double HEIGHT = 700.0;

    private final ApplicationAudio applicationAudio;

    private final Runnable backAction;

    private final CheckBox musicEnabled =
            new CheckBox("Enabled");

    private final CheckBox effectsEnabled =
            new CheckBox("Enabled");

    private final Slider musicVolume =
            new Slider(0.0, 1.0, 0.5);

    private final Slider effectsVolume =
            new Slider(0.0, 1.0, 0.7);

    private final Label musicPercentage =
            new Label();

    private final Label effectsPercentage =
            new Label();

    private final Label statusLabel =
            new Label();

    private AudioSettings savedSettings;

    private boolean updatingControls;

    private Scene scene;

    public AudioSettingsView(
            ApplicationAudio applicationAudio,
            Runnable backAction) {

        this.applicationAudio =
                Objects.requireNonNull(applicationAudio);

        this.backAction =
                Objects.requireNonNull(backAction);

        savedSettings =
                applicationAudio.getSettings();

        configureControls();

        displaySettings(savedSettings);

        setStatus(
                "Audio preferences are saved locally.",
                false
        );
    }

    // =====================================================
    // Scene construction
    // =====================================================

    public Scene createScene() {

        if (scene != null) {

            return scene;
        }

        BorderPane root =
                new BorderPane();

        root.setId("audio-settings-root");

        root.getStyleClass().add(
                "audio-settings-root"
        );

        root.setPadding(
                new Insets(28, 40, 28, 40)
        );

        root.setTop(createHeader());

        root.setCenter(createContent());

        root.setBottom(createFooter());

        BorderPane.setMargin(
                root.getTop(),
                new Insets(0, 0, 22, 0)
        );

        BorderPane.setMargin(
                root.getBottom(),
                new Insets(16, 0, 0, 0)
        );

        scene =
                new Scene(
                        root,
                        WIDTH,
                        HEIGHT
                );

        scene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        STYLESHEET
                ).toExternalForm()
        );

        scene.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.ESCAPE) {

                event.consume();

                returnToMenu();
            }
        });

        return scene;
    }

    // =====================================================
    // Header
    // =====================================================

    private VBox createHeader() {

        Label title =
                new Label("SETTINGS");

        title.getStyleClass().add(
                "settings-title"
        );

        Label subtitle =
                new Label(
                        "Customise your gameplay experience"
                );

        subtitle.getStyleClass().add(
                "settings-subtitle"
        );

        VBox header =
                new VBox(
                        6,
                        title,
                        subtitle
                );

        header.setAlignment(Pos.CENTER);

        return header;
    }

    // =====================================================
    // Main settings content
    // =====================================================

    private VBox createContent() {

        VBox musicCard =
                createAudioCard(
                        "BACKGROUND MUSIC",
                        "Menu and gameplay background music",
                        musicEnabled,
                        musicVolume,
                        musicPercentage,
                        "Music volume"
                );

        VBox effectsCard =
                createAudioCard(
                        "SOUND EFFECTS",
                        "Coins, power-ups and game events",
                        effectsEnabled,
                        effectsVolume,
                        effectsPercentage,
                        "Sound effects volume"
                );

        VBox information =
                createGameInformation();

        VBox content =
                new VBox(
                        16,
                        musicCard,
                        effectsCard,
                        information
                );

        content.setAlignment(Pos.TOP_CENTER);

        return content;
    }

    // =====================================================
    // Reusable audio settings card
    // =====================================================

    private VBox createAudioCard(
            String titleText,
            String descriptionText,
            CheckBox enabled,
            Slider volume,
            Label percentage,
            String volumeText) {

        Label title =
                new Label(titleText);

        title.getStyleClass().add(
                "audio-card-title"
        );

        Label description =
                new Label(descriptionText);

        description.getStyleClass().add(
                "audio-card-description"
        );

        description.setWrapText(true);

        VBox heading =
                new VBox(
                        4,
                        title,
                        description
                );

        HBox.setHgrow(
                heading,
                Priority.ALWAYS
        );

        HBox top =
                new HBox(
                        12,
                        heading,
                        enabled
                );

        top.setAlignment(Pos.CENTER_LEFT);

        Label volumeLabel =
                new Label(volumeText);

        volumeLabel.getStyleClass().add(
                "volume-label"
        );

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS
        );

        HBox volumeHeading =
                new HBox(
                        8,
                        volumeLabel,
                        spacer,
                        percentage
                );

        volumeHeading.setAlignment(
                Pos.CENTER_LEFT
        );

        VBox card =
                new VBox(
                        10,
                        top,
                        volumeHeading,
                        volume
                );

        card.getStyleClass().add(
                "audio-card"
        );

        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // =====================================================
    // Existing game configuration information
    // =====================================================

    private VBox createGameInformation() {

        GameConfig config =
                GameConfig.defaults();

        Label title =
                new Label("GAME INFORMATION");

        title.getStyleClass().add(
                "audio-card-title"
        );

        Label configuration =
                new Label(
                        "Default board: "
                                + config.getWidth()
                                + " × "
                                + config.getHeight()
                                + "    |    Power-ups: "
                                + (config.isPowerUp()
                                ? "Enabled"
                                : "Disabled")
                );

        configuration.getStyleClass().add(
                "audio-card-description"
        );

        configuration.setWrapText(true);

        Label modeInformation =
                new Label(
                        "Adventure uses level-specific settings. "
                                + "Endless difficulty is selected "
                                + "before gameplay."
                );

        modeInformation.getStyleClass().add(
                "audio-card-description"
        );

        modeInformation.setWrapText(true);

        VBox information =
                new VBox(
                        6,
                        title,
                        configuration,
                        modeInformation
                );

        information.getStyleClass().add(
                "settings-information"
        );

        return information;
    }

    // =====================================================
    // Footer actions
    // =====================================================

    private VBox createFooter() {

        Button restoreButton =
                new Button("Restore Defaults");

        restoreButton.setId(
                "audio-restore-defaults-button"
        );

        restoreButton.getStyleClass().add(
                "settings-secondary-button"
        );

        restoreButton.setOnAction(
                event -> restoreDefaults()
        );

        Button saveButton =
                new Button("Save Settings");

        saveButton.setId(
                "audio-save-button"
        );

        saveButton.getStyleClass().add(
                "settings-primary-button"
        );

        saveButton.setOnAction(
                event -> saveSettings()
        );

        restoreButton.setMaxWidth(
                Double.MAX_VALUE
        );

        saveButton.setMaxWidth(
                Double.MAX_VALUE
        );

        HBox.setHgrow(
                restoreButton,
                Priority.ALWAYS
        );

        HBox.setHgrow(
                saveButton,
                Priority.ALWAYS
        );

        restoreButton.setPrefWidth(300);

        saveButton.setPrefWidth(300);

        HBox actions =
                new HBox(
                        12,
                        restoreButton,
                        saveButton
                );

        Button backButton =
                new Button("← Back to Main Menu");

        backButton.setId(
                "audio-back-button"
        );

        backButton.getStyleClass().add(
                "settings-secondary-button"
        );

        backButton.setMaxWidth(
                Double.MAX_VALUE
        );

        backButton.setOnAction(
                event -> returnToMenu()
        );

        statusLabel.setId(
                "audio-settings-status"
        );

        statusLabel.setWrapText(true);

        statusLabel.setMaxWidth(
                Double.MAX_VALUE
        );

        statusLabel.setAlignment(
                Pos.CENTER
        );

        VBox footer =
                new VBox(
                        10,
                        actions,
                        statusLabel,
                        backButton
                );

        footer.setAlignment(Pos.CENTER);

        return footer;
    }

    // =====================================================
    // Control configuration
    // =====================================================

    private void configureControls() {

        musicEnabled.setId(
                "music-enabled"
        );

        effectsEnabled.setId(
                "sound-effects-enabled"
        );

        musicEnabled.setAccessibleText(
                "Enable background music"
        );

        effectsEnabled.setAccessibleText(
                "Enable sound effects"
        );

        configureSlider(
                musicVolume,
                "music-volume-slider",
                "Music volume"
        );

        configureSlider(
                effectsVolume,
                "sound-effects-volume-slider",
                "Sound effects volume"
        );

        musicPercentage.setId(
                "music-volume-percentage"
        );

        effectsPercentage.setId(
                "sound-effects-volume-percentage"
        );

        musicPercentage.getStyleClass().add(
                "volume-percentage"
        );

        effectsPercentage.getStyleClass().add(
                "volume-percentage"
        );

        musicPercentage.textProperty().bind(
                Bindings.createStringBinding(
                        () -> formatPercentage(
                                musicVolume.getValue()
                        ),
                        musicVolume.valueProperty()
                )
        );

        effectsPercentage.textProperty().bind(
                Bindings.createStringBinding(
                        () -> formatPercentage(
                                effectsVolume.getValue()
                        ),
                        effectsVolume.valueProperty()
                )
        );

        // Disable sliders without losing their values.

        musicVolume.disableProperty().bind(
                musicEnabled.selectedProperty().not()
        );

        effectsVolume.disableProperty().bind(
                effectsEnabled.selectedProperty().not()
        );

        musicEnabled.selectedProperty().addListener(
                (observable, oldValue, newValue) ->
                        markChanged()
        );

        effectsEnabled.selectedProperty().addListener(
                (observable, oldValue, newValue) ->
                        markChanged()
        );

        musicVolume.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        markChanged()
        );

        effectsVolume.valueProperty().addListener(
                (observable, oldValue, newValue) ->
                        markChanged()
        );
    }

    private static void configureSlider(
            Slider slider,
            String id,
            String accessibleText) {

        slider.setId(id);

        slider.setAccessibleText(accessibleText);

        slider.setBlockIncrement(0.05);

        slider.setMajorTickUnit(0.25);

        slider.setSnapToTicks(false);

        slider.setMaxWidth(Double.MAX_VALUE);
    }

    private static String formatPercentage(
            double volume) {

        return Math.round(volume * 100) + "%";
    }

    // =====================================================
    // Settings management
    // =====================================================

    private AudioSettings readControls() {

        return new AudioSettings(

                musicEnabled.isSelected(),

                effectsEnabled.isSelected(),

                musicVolume.getValue(),

                effectsVolume.getValue()
        );
    }

    private void displaySettings(
            AudioSettings settings) {

        updatingControls = true;

        try {

            musicEnabled.setSelected(
                    settings.musicEnabled()
            );

            effectsEnabled.setSelected(
                    settings.soundEffectsEnabled()
            );

            musicVolume.setValue(
                    settings.musicVolume()
            );

            effectsVolume.setValue(
                    settings.soundEffectsVolume()
            );

        } finally {

            updatingControls = false;
        }
    }

    private void markChanged() {

        if (updatingControls) {

            return;
        }

        if (readControls().equals(savedSettings)) {

            setStatus(
                    "No unsaved changes.",
                    false
            );

        } else {

            setStatus(
                    "Unsaved changes. Select Save Settings.",
                    false
            );
        }
    }

    // =====================================================
    // Restore default preferences
    // =====================================================

    private void restoreDefaults() {

        displaySettings(
                AudioSettings.defaults()
        );

        setStatus(
                "Defaults restored. Select Save Settings to apply.",
                false
        );
    }

    // =====================================================
    // Save preferences
    // =====================================================

    private void saveSettings() {

        AudioSettings updated =
                readControls();

        try {

            applicationAudio.saveSettings(updated);

            savedSettings = updated;

            setStatus(
                    "Audio settings saved successfully.",
                    false
            );

        } catch (IOException
                 | SecurityException exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to save audio settings",
                    exception
            );

            setStatus(
                    "Unable to save settings. "
                            + "Your previous preferences are unchanged.",
                    true
            );
        }
    }

    // =====================================================
    // Navigation
    // =====================================================

    private void returnToMenu() {

        // Discard unsaved changes.

        displaySettings(
                savedSettings
        );

        setStatus(
                "Audio preferences are saved locally.",
                false
        );

        backAction.run();
    }

    // =====================================================
    // Status presentation
    // =====================================================

    private void setStatus(
            String message,
            boolean error) {

        statusLabel.setText(message);

        statusLabel.getStyleClass().removeAll(
                "settings-status",
                "settings-error"
        );

        statusLabel.getStyleClass().add(
                error
                        ? "settings-error"
                        : "settings-status"
        );
    }
}
