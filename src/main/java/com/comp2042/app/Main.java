package com.comp2042.app;

import com.comp2042.audio.ApplicationAudio;
import com.comp2042.audio.JavaFxAudioService;

import com.comp2042.persistence.FileAudioSettingsRepository;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBase;
import javafx.stage.Stage;

/**
 * Entry point and JavaFX application lifecycle owner
 * for the Snake game.
 *
 * <p>Initialises application-wide audio services,
 * creates the view manager and displays the main menu.</p>
 *
 * <p>F10 - Owns the shared audio coordinator and releases
 * its resources when the application shuts down.</p>
 *
 * @see ViewManager
 * @see ApplicationAudio
 */
public class Main extends Application {

    /** Shared manager responsible for application windows. */
    private static ViewManager viewManager;

    // F10 - Application-wide audio ownership.

    /** Shared coordinator responsible for application audio. */
    private static ApplicationAudio applicationAudio;

    /**
     * Initialises the application and displays the main menu.
     *
     * <p>Creates the audio coordinator using JavaFX playback
     * and file-based audio settings persistence.</p>
     *
     * <p>Registers a menu-window event filter for button
     * interaction sounds before requesting background music.</p>
     *
     * <p>The application uses the stage owned by
     * {@link ViewManager}, rather than the supplied
     * JavaFX primary stage.</p>
     *
     * @param primaryStage the primary stage supplied by JavaFX
     */
    @Override
    public void start(Stage primaryStage) {

        applicationAudio =
                new ApplicationAudio(
                        new JavaFxAudioService(),
                        new FileAudioSettingsRepository()
                );

        viewManager = new ViewManager();

        viewManager.initialiseMainMenu();

        // F10 - Play a click sound for buttons
        // across the primary menu window.

        viewManager.getPrimaryStage()
                .addEventFilter(
                        ActionEvent.ACTION,
                        event -> {

                            if (event.getTarget() instanceof ButtonBase
                                    || event.getSource() instanceof ButtonBase) {

                                applicationAudio.playMenuClick();
                            }
                        }
                );

        // F10 - Start looping main menu music.

        applicationAudio.showMenu();
    }

    /**
     * Releases application-owned audio resources during shutdown.
     *
     * <p>Clears the shared audio reference after closing
     * the audio coordinator.</p>
     */
    @Override
    public void stop() {

        // F10 - Release all media resources
        // when the JavaFX application shuts down.

        if (applicationAudio != null) {

            applicationAudio.close();

            applicationAudio = null;
        }
    }

    /**
     * Returns the shared application view manager.
     *
     * @return the view manager, or null before initialisation
     */
    public static ViewManager getViewManager() {

        return viewManager;
    }

    /**
     * Returns the shared application audio coordinator.
     *
     * @return the audio coordinator, or null before
     *         initialisation or after shutdown
     */
    public static ApplicationAudio getApplicationAudio() {

        return applicationAudio;
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments passed to JavaFX
     */
    public static void main(String[] args) {

        launch(args);
    }
}