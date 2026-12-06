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
 * <p>Changes are applied only after the player explicitly
 * saves the configuration.</p>
 *
 * <p>Provides independent controls for background music
 * and sound effects, including enablement and volume.</p>
 *
 * <p>Maintains a reference to the last saved settings
 * to distinguish pending changes from persisted preferences.
 * Returning to the main menu discards unsaved edits.</p>
 *
 * <p>Audio playback and persistence are delegated to
 * {@link ApplicationAudio}.</p>
 *
 * @see AudioSettings
 * @see ApplicationAudio
 */
public final class AudioSettingsView {

    /** Logger used to report audio preference storage failures. */
    private static final Logger LOGGER =
            GameLogger.getLogger(AudioSettingsView.class);

    /** Classpath location of the audio settings stylesheet. */
    private static final String STYLESHEET =
            "/css/audio-settings.css";

    /** Initial settings scene width in pixels. */
    private static final double WIDTH = 760.0;

    /** Initial settings scene height in pixels. */
    private static final double HEIGHT = 700.0;

    /** Application-wide audio and preference coordinator. */
    private final ApplicationAudio applicationAudio;

    /** Operation returning to the main menu. */
    private final Runnable backAction;

    /** Checkbox controlling background music enablement. */
    private final CheckBox musicEnabled =
            new CheckBox("Enabled");

    /** Checkbox controlling sound effect enablement. */
    private final CheckBox effectsEnabled =
            new CheckBox("Enabled");

    /** Slider representing background music volume from zero to one. */
    private final Slider musicVolume =
            new Slider(0.0, 1.0, 0.5);

    /** Slider representing sound effect volume from zero to one. */
    private final Slider effectsVolume =
            new Slider(0.0, 1.0, 0.7);

    /** Label displaying the selected music volume percentage. */
    private final Label musicPercentage =
            new Label();

    /** Label displaying the selected sound effect volume percentage. */
    private final Label effectsPercentage =
            new Label();

    /** Label displaying save status and validation feedback. */
    private final Label statusLabel =
            new Label();

    /** Most recently loaded or successfully saved audio preferences. */
    private AudioSettings savedSettings;

    /** Suppresses change notifications during programmatic updates. */
    private boolean updatingControls;

    /** Cached settings scene, created on first request. */
    private Scene scene;

    /**
     * Creates an audio settings interface.
     *
     * <p>Loads the current preferences from the application
     * audio coordinator, configures the graphical controls
     * and displays the saved values.</p>
     *
     * @param applicationAudio the application audio coordinator
     * @param backAction the operation returning to the main menu
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Creates the audio settings scene on first request.
     *
     * <p>Constructs the header, settings content and footer,
     * attaches the shared stylesheet and registers Escape
     * as a shortcut for returning to the main menu.</p>
     *
     * <p>Subsequent calls return the previously created scene.</p>
     *
     * @return the existing or newly created settings scene
     */
    public Scene createScene() {

        if (scene != null) {
            return scene;
        }

        BorderPane root = new BorderPane();

        root.setId("audio-settings-root");
        root.getStyleClass().add("audio-settings-root");
        root.setPadding(new Insets(28, 40, 28, 40));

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

        scene = new Scene(root, WIDTH, HEIGHT);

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

    /**
     * Creates the settings screen heading and subtitle.
     *
     * @return the configured header container
     */
    private VBox createHeader() {

        Label title = new Label("SETTINGS");

        title.getStyleClass().add("settings-title");

        Label subtitle = new Label(
                "Customise your gameplay experience"
        );

        subtitle.getStyleClass().add("settings-subtitle");

        VBox header = new VBox(6, title, subtitle);

        header.setAlignment(Pos.CENTER);

        return header;
    }

    // =====================================================
    // Main settings content
    // =====================================================

    /**
     * Creates the primary settings content.
     *
     * <p>Includes separate music and sound effect cards,
     * followed by informational game configuration details.</p>
     *
     * @return the settings content container
     */
    private VBox createContent() {

        VBox musicCard = createAudioCard(
                "BACKGROUND MUSIC",
                "Menu and gameplay background music",
                musicEnabled,
                musicVolume,
                musicPercentage,
                "Music volume"
        );

        VBox effectsCard = createAudioCard(
                "SOUND EFFECTS",
                "Coins, power-ups and game events",
                effectsEnabled,
                effectsVolume,
                effectsPercentage,
                "Sound effects volume"
        );

        VBox information = createGameInformation();

        VBox content = new VBox(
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

    /**
     * Creates a reusable audio preference card.
     *
     * <p>Combines a heading, description, enablement checkbox,
     * volume slider and volume percentage label.</p>
     *
     * <p>The supplied controls are reused rather than creating
     * independent preference state for each card.</p>
     *
     * @param titleText the audio category heading
     * @param descriptionText the description of the audio category
     * @param enabled the checkbox controlling audio enablement
     * @param volume the slider controlling volume
     * @param percentage the label displaying the volume percentage
     * @param volumeText the descriptive volume heading
     * @return the configured audio preference card
     */
    private VBox createAudioCard(
            String titleText,
            String descriptionText,
            CheckBox enabled,
            Slider volume,
            Label percentage,
            String volumeText) {

        Label title = new Label(titleText);

        title.getStyleClass().add("audio-card-title");

        Label description = new Label(descriptionText);

        description.getStyleClass().add(
                "audio-card-description"
        );

        description.setWrapText(true);

        VBox heading = new VBox(4, title, description);

        HBox.setHgrow(heading, Priority.ALWAYS);

        HBox top = new HBox(12, heading, enabled);

        top.setAlignment(Pos.CENTER_LEFT);

        Label volumeLabel = new Label(volumeText);

        volumeLabel.getStyleClass().add("volume-label");

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox volumeHeading = new HBox(
                8,
                volumeLabel,
                spacer,
                percentage
        );

        volumeHeading.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(
                10,
                top,
                volumeHeading,
                volume
        );

        card.getStyleClass().add("audio-card");
        card.setMaxWidth(Double.MAX_VALUE);

        return card;
    }

    // =====================================================
    // Existing game configuration information
    // =====================================================

    /**
     * Creates a read-only summary of the default game settings.
     *
     * <p>Obtains the default board dimensions and power-up
     * availability from {@link GameConfig#defaults()}.
     * Also explains how Adventure and Endless configurations
     * are selected.</p>
     *
     * @return the game information container
     */
    private VBox createGameInformation() {

        GameConfig config = GameConfig.defaults();

        Label title = new Label("GAME INFORMATION");

        title.getStyleClass().add("audio-card-title");

        Label configuration = new Label(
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

        Label modeInformation = new Label(
                "Adventure uses level-specific settings. "
                        + "Endless difficulty is selected "
                        + "before gameplay."
        );

        modeInformation.getStyleClass().add(
                "audio-card-description"
        );

        modeInformation.setWrapText(true);

        VBox information = new VBox(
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

    /**
     * Creates the settings action buttons and feedback area.
     *
     * <p>Provides Restore Defaults, Save Settings and
     * Back to Main Menu actions.</p>
     *
     * @return the configured footer container
     */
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

        Button saveButton = new Button("Save Settings");

        saveButton.setId("audio-save-button");

        saveButton.getStyleClass().add(
                "settings-primary-button"
        );

        saveButton.setOnAction(
                event -> saveSettings()
        );

        restoreButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(restoreButton, Priority.ALWAYS);
        HBox.setHgrow(saveButton, Priority.ALWAYS);

        restoreButton.setPrefWidth(300);
        saveButton.setPrefWidth(300);

        HBox actions = new HBox(
                12,
                restoreButton,
                saveButton
        );

        Button backButton =
                new Button("← Back to Main Menu");

        backButton.setId("audio-back-button");

        backButton.getStyleClass().add(
                "settings-secondary-button"
        );

        backButton.setMaxWidth(Double.MAX_VALUE);

        backButton.setOnAction(
                event -> returnToMenu()
        );

        statusLabel.setId("audio-settings-status");
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(Double.MAX_VALUE);
        statusLabel.setAlignment(Pos.CENTER);

        VBox footer = new VBox(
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

    /**
     * Configures audio controls, property bindings and listeners.
     *
     * <p>Volume labels are bound to their corresponding
     * slider values. Each slider is disabled while its
     * associated audio category is disabled, without
     * discarding the selected volume.</p>
     *
     * <p>Change listeners update the unsaved-change
     * status whenever the player edits a preference.</p>
     */
    private void configureControls() {

        musicEnabled.setId("music-enabled");
        effectsEnabled.setId("sound-effects-enabled");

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

    /**
     * Applies shared configuration to a volume slider.
     *
     * @param slider the slider to configure
     * @param id the graphical component identifier
     * @param accessibleText the accessible description of the control
     */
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

    /**
     * Formats a normalised volume as a whole percentage.
     *
     * @param volume the volume expressed on a zero-to-one scale
     * @return the rounded percentage followed by a percent sign
     */
    private static String formatPercentage(double volume) {

        return Math.round(volume * 100) + "%";
    }

    // =====================================================
    // Settings management
    // =====================================================

    /**
     * Captures the currently selected graphical preferences.
     *
     * <p>Creates a settings value without applying or persisting it.</p>
     *
     * @return the settings represented by the current controls
     */
    private AudioSettings readControls() {

        return new AudioSettings(
                musicEnabled.isSelected(),
                effectsEnabled.isSelected(),
                musicVolume.getValue(),
                effectsVolume.getValue()
        );
    }

    /**
     * Updates graphical controls using the supplied preferences.
     *
     * <p>Change notifications are suppressed while the controls
     * are being updated. The suppression flag is cleared even
     * if a graphical update fails.</p>
     *
     * @param settings the preferences to display
     */
    private void displaySettings(AudioSettings settings) {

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

    /**
     * Updates the status according to whether edits remain unsaved.
     *
     * <p>Compares the current control values with the last
     * saved settings. Programmatic control updates are ignored.</p>
     */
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

    /**
     * Displays the default audio preferences for editing.
     *
     * <p>Does not persist or apply the defaults until the
     * player explicitly saves the settings.</p>
     */
    private void restoreDefaults() {

        displaySettings(AudioSettings.defaults());

        setStatus(
                "Defaults restored. Select Save Settings to apply.",
                false
        );
    }

    // =====================================================
    // Save preferences
    // =====================================================

    /**
     * Saves the current audio preferences.
     *
     * <p>Delegates persistence and application to the audio
     * coordinator. The local saved-settings reference is
     * replaced only after the operation returns successfully.</p>
     *
     * <p>Input/output and security failures are logged
     * and reported through the status label.</p>
     */
    private void saveSettings() {

        AudioSettings updated = readControls();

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

    /**
     * Discards unsaved edits and returns to the main menu.
     *
     * <p>Restores the graphical controls to the last saved
     * preferences before executing the navigation callback.</p>
     */
    private void returnToMenu() {

        // Discard unsaved changes.

        displaySettings(savedSettings);

        setStatus(
                "Audio preferences are saved locally.",
                false
        );

        backAction.run();
    }

    // =====================================================
    // Status presentation
    // =====================================================

    /**
     * Displays feedback using the appropriate status styling.
     *
     * @param message the feedback message to display
     * @param error whether the message represents an error
     */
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