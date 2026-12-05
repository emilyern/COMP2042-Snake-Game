package com.comp2042.view;

import com.comp2042.controller.SaveGameController;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;

import javafx.stage.Modality;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * F11 - Save Game action for the pause menu.
 *
 * Saving and confirmation do not resume gameplay.
 */
public final class PauseSaveButton {

    private static final Logger LOGGER =
            Logger.getLogger(
                    PauseSaveButton.class.getName()
            );

    private PauseSaveButton() {
    }

    // =====================================================
    // Create Save Game button
    // =====================================================

    public static Button create(
            Window owner,
            SaveGameController controller) {

        Objects.requireNonNull(owner);

        Objects.requireNonNull(controller);

        Button button =
                new Button("Save Game");

        button.setId("pause-save-button");

        button.setAccessibleText(
                "Save current gameplay progress"
        );

        button.setMaxWidth(Double.MAX_VALUE);

        button.setMnemonicParsing(false);

        button.setOnAction(event -> {

            button.setDisable(true);

            try {

                saveGame(owner, controller);

            } finally {

                button.setDisable(false);
            }
        });

        return button;
    }

    // =====================================================
    // Save action
    // =====================================================

    private static void saveGame(
            Window owner,
            SaveGameController controller) {

        try {

            SaveGameController.Result result =
                    controller.saveCurrentGame(
                            () -> confirmOverwrite(owner)
                    );

            switch (result) {

                case SAVED -> showMessage(
                        owner,
                        Alert.AlertType.INFORMATION,
                        "Game Saved",
                        "Your gameplay has been saved.",
                        "You can continue playing or return "
                                + "to the main menu. "
                                + "Your saved progress will remain "
                                + "available after restarting "
                                + "the application."
                );

                case CANCELLED -> {
                    // Existing save remains unchanged.
                }

                case NOT_PAUSED -> showMessage(
                        owner,
                        Alert.AlertType.WARNING,
                        "Unable to Save",
                        "Gameplay is not available for saving.",
                        "Pause an unfinished game before "
                                + "attempting to save."
                );
            }

        } catch (IOException
                 | SecurityException
                 | IllegalArgumentException
                 | IllegalStateException exception) {

            LOGGER.log(
                    Level.WARNING,
                    "Unable to save gameplay",
                    exception
            );

            showMessage(
                    owner,
                    Alert.AlertType.ERROR,
                    "Save Failed",
                    "Your game could not be saved.",
                    "Please check the available storage "
                            + "and try again. "
                            + "Your current gameplay remains paused."
            );
        }
    }

    // =====================================================
    // Overwrite confirmation
    // =====================================================

    private static boolean confirmOverwrite(
            Window owner) {

        Alert alert = createAlert(
                owner,
                Alert.AlertType.CONFIRMATION,
                "Overwrite Saved Game",
                "A saved game already exists for this mode.",
                "Saving the current game will replace "
                        + "the previous saved progress. "
                        + "Do you want to continue?"
        );

        alert.getButtonTypes().setAll(
                ButtonType.YES,
                ButtonType.CANCEL
        );

        return alert.showAndWait()
                .filter(ButtonType.YES::equals)
                .isPresent();
    }

    // =====================================================
    // Feedback dialogs
    // =====================================================

    private static void showMessage(
            Window owner,
            Alert.AlertType type,
            String title,
            String header,
            String content) {

        createAlert(
                owner,
                type,
                title,
                header,
                content
        ).showAndWait();
    }

    private static Alert createAlert(
            Window owner,
            Alert.AlertType type,
            String title,
            String header,
            String content) {

        Alert alert = new Alert(type);

        alert.initOwner(owner);

        alert.initModality(
                Modality.WINDOW_MODAL
        );

        alert.setTitle(title);

        alert.setHeaderText(header);

        alert.setContentText(content);

        alert.getDialogPane().setPrefWidth(440);

        return alert;
    }
}