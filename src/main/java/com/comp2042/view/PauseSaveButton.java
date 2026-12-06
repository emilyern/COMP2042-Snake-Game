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
 * <p>Saving and confirmation do not resume gameplay.</p>
 *
 * <p>Creates a graphical Save Game button and coordinates
 * overwrite confirmation and save-result feedback.</p>
 *
 * <p>The actual save operation is delegated to
 * {@link SaveGameController}, keeping persistence and
 * gameplay eligibility rules outside the graphical view.</p>
 *
 * <p>Dialogs are modal to the owning gameplay window.
 * The save button is temporarily disabled while its
 * action is being processed.</p>
 *
 * @see PauseOverlay
 * @see SaveGameController
 */
public final class PauseSaveButton {

    /** Logger used to record saved-game operation failures. */
    private static final Logger LOGGER =
            Logger.getLogger(
                    PauseSaveButton.class.getName()
            );

    /**
     * Prevents instantiation of this utility class.
     */
    private PauseSaveButton() {
    }

    // =====================================================
    // Create Save Game button
    // =====================================================

    /**
     * Creates a Save Game button for the pause menu.
     *
     * <p>The button includes accessible descriptive text
     * and delegates save operations to the supplied controller.</p>
     *
     * <p>While a save action is being processed, the button
     * is disabled to prevent repeated activation through
     * the same graphical control.</p>
     *
     * <p>A finally block restores the button's enabled state,
     * including when the operation fails.</p>
     *
     * @param owner the gameplay window owning feedback dialogs
     * @param controller the controller coordinating save operations
     * @return the configured Save Game button
     * @throws NullPointerException if either argument is null
     */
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

    /**
     * Executes the save action and presents its outcome.
     *
     * <p>Overwrite confirmation is supplied to the controller
     * as a callback and is requested only when required by
     * the save operation.</p>
     *
     * <p>A successful save displays an information dialog.
     * Cancellation leaves the existing save unchanged.
     * Ineligible gameplay produces a warning dialog.</p>
     *
     * <p>Input/output, security, argument validation and
     * lifecycle failures are logged and reported through
     * an error dialog.</p>
     *
     * <p>This method does not issue a gameplay resume request.</p>
     *
     * @param owner the gameplay window owning the dialogs
     * @param controller the controller performing the save operation
     */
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

    /**
     * Requests permission to replace an existing saved game.
     *
     * <p>Displays a confirmation dialog explaining that
     * the previous saved progress for the current mode
     * will be replaced.</p>
     *
     * <p>Only an explicit Yes response authorises replacement.
     * Cancelling or closing the dialog declines the operation.</p>
     *
     * @param owner the gameplay window owning the dialog
     * @return {@code true} if replacement is explicitly confirmed;
     *         otherwise {@code false}
     */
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

    /**
     * Displays a save-related feedback dialog.
     *
     * <p>Waits for the dialog to be dismissed before returning.</p>
     *
     * @param owner the window owning the dialog
     * @param type the category of feedback
     * @param title the dialog window title
     * @param header the primary message heading
     * @param content the detailed explanatory message
     */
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

    /**
     * Creates a consistently configured save-related dialog.
     *
     * <p>Assigns the owner, window modality, title,
     * header, content and preferred dialog width.</p>
     *
     * <p>The dialog is constructed but not displayed
     * by this method.</p>
     *
     * @param owner the window owning the dialog
     * @param type the JavaFX alert type
     * @param title the dialog window title
     * @param header the primary message heading
     * @param content the detailed explanatory message
     * @return the configured alert
     */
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