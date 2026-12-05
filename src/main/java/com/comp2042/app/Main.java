
package com.comp2042.app;

import com.comp2042.audio.ApplicationAudio;
import com.comp2042.audio.JavaFxAudioService;

import com.comp2042.persistence.FileAudioSettingsRepository;

import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.scene.control.ButtonBase;
import javafx.stage.Stage;

public class Main extends Application {

    private static ViewManager viewManager;

    // F10 - Application-wide audio ownership.

    private static ApplicationAudio applicationAudio;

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

    @Override
    public void stop() {

        // F10 - Release all media resources
        // when the JavaFX application shuts down.

        if (applicationAudio != null) {

            applicationAudio.close();

            applicationAudio = null;
        }
    }

    public static ViewManager getViewManager() {

        return viewManager;
    }

    public static ApplicationAudio getApplicationAudio() {

        return applicationAudio;
    }

    public static void main(String[] args) {

        launch(args);
    }
}
