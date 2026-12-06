package com.comp2042.view;

import com.comp2042.controller.LeaderboardSubmission;
import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardEntry;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

// F09 - Collect a player name for a qualifying score.

/**
 * Presents a dialog for submitting a qualifying leaderboard result.
 *
 * <p>Displays the completed gameplay statistics and allows
 * the player to enter a name or skip score submission.</p>
 *
 * <p>Name validation is delegated to the leaderboard model,
 * while qualification and persistence are coordinated through
 * {@link LeaderboardSubmission}.</p>
 *
 * <p>Invalid input and unsuccessful submission attempts
 * prevent the dialog from closing automatically.</p>
 *
 * @see CompletedScore
 * @see LeaderboardEntry
 * @see LeaderboardSubmission
 */
public final class HighScoreDialog {

    /**
     * Prevents instantiation of this utility class.
     */
    private HighScoreDialog() {
    }

    /**
     * Displays the score submission dialog and waits for dismissal.
     *
     * @param owner the gameplay stage owning the dialog
     * @param submission the coordinator for the qualifying result
     * @throws NullPointerException if either argument is null
     */
    public static void show(
            Stage owner,
            LeaderboardSubmission submission) {

        createDialog(owner, submission)
                .showAndWait();
    }

    /**
     * Constructs the score submission dialog without displaying it.
     *
     * <p>Displays the result's category, final score and
     * collected coin count. The Save Score button is initially
     * disabled and becomes available when the entered name
     * passes validation and the result has not been submitted.</p>
     *
     * <p>Submission failures consume the button action so
     * that the player can retry or skip submission.</p>
     *
     * <p>Separating dialog creation from presentation also
     * allows the constructed controls to be inspected in tests.</p>
     *
     * @param owner the stage owning the modal dialog
     * @param submission the score submission coordinator
     * @return the configured leaderboard dialog
     * @throws NullPointerException if either argument is null
     */
    static Dialog<ButtonType> createDialog(
            Stage owner,
            LeaderboardSubmission submission) {

        Objects.requireNonNull(owner);
        Objects.requireNonNull(submission);

        CompletedScore result = submission.getResult();

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.initOwner(owner);
        dialog.initModality(Modality.WINDOW_MODAL);
        dialog.setTitle("Leaderboard");
        dialog.setResizable(false);

        DialogPane pane = dialog.getDialogPane();

        pane.setId("high-score-dialog");
        pane.setPrefWidth(430);

        pane.setStyle(
                "-fx-background-color: #f5f8ef;"
        );

        ButtonType saveType = new ButtonType(
                "Save Score",
                ButtonBar.ButtonData.OK_DONE
        );

        ButtonType skipType = new ButtonType(
                "Skip",
                ButtonBar.ButtonData.CANCEL_CLOSE
        );

        pane.getButtonTypes().addAll(saveType, skipType);

        // =================================================
        // Heading
        // =================================================

        Label heading = new Label("LEADERBOARD QUALIFIED!");

        heading.setStyle(
                "-fx-font-size: 22px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #287343;"
        );

        heading.setWrapText(true);

        Label description = new Label(
                "Your score qualifies for the Top 10. "
                        + "Enter your name to save your result."
        );

        description.setWrapText(true);

        description.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-text-fill: #526354;"
        );

        Label category = new Label(
                result.category().getDisplayName()
        );

        category.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #354e3d;"
        );

        // =================================================
        // Score summary
        // =================================================

        VBox scoreCard = createStatCard(
                "FINAL SCORE",
                String.valueOf(result.score())
        );

        VBox coinCard = createStatCard(
                "COINS COLLECTED",
                String.valueOf(result.coinsCollected())
        );

        HBox statistics = new HBox(
                12,
                scoreCard,
                coinCard
        );

        HBox.setHgrow(scoreCard, Priority.ALWAYS);
        HBox.setHgrow(coinCard, Priority.ALWAYS);

        // =================================================
        // Player name
        // =================================================

        Label nameLabel = new Label("Player name");

        nameLabel.setStyle(
                "-fx-font-size: 13px;"
                        + "-fx-font-weight: bold;"
        );

        TextField nameField = new TextField();

        nameField.setId("leaderboard-player-name");
        nameField.setPromptText("Enter your name");

        nameField.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-padding: 10px;"
                        + "-fx-background-radius: 6px;"
        );

        nameLabel.setLabelFor(nameField);

        Label characterCount = new Label(
                "0 / " + LeaderboardEntry.MAX_NAME_LENGTH
        );

        characterCount.setStyle(
                "-fx-font-size: 11px;"
                        + "-fx-text-fill: #657567;"
        );

        Label validationMessage = new Label();

        validationMessage.setId(
                "leaderboard-validation-message"
        );

        validationMessage.setWrapText(true);

        validationMessage.setStyle(
                "-fx-font-size: 12px;"
                        + "-fx-text-fill: #b83232;"
        );

        validationMessage.setVisible(false);

        validationMessage.managedProperty().bind(
                validationMessage.visibleProperty()
        );

        VBox nameSection = new VBox(
                6,
                nameLabel,
                nameField,
                characterCount,
                validationMessage
        );

        VBox content = new VBox(
                14,
                heading,
                description,
                category,
                statistics,
                nameSection
        );

        content.setPadding(new Insets(18));

        pane.setContent(content);

        // =================================================
        // Dialog buttons
        // =================================================

        Button saveButton =
                (Button) pane.lookupButton(saveType);

        saveButton.setId("leaderboard-save-button");
        saveButton.setDefaultButton(true);
        saveButton.setDisable(true);

        saveButton.setStyle(
                "-fx-background-color: #287343;"
                        + "-fx-text-fill: white;"
                        + "-fx-font-weight: bold;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-padding: 9px 18px;"
        );

        Button skipButton =
                (Button) pane.lookupButton(skipType);

        skipButton.setId("leaderboard-skip-button");
        skipButton.setCancelButton(true);

        skipButton.setStyle(
                "-fx-background-color: #e0e8dc;"
                        + "-fx-text-fill: #354e3d;"
                        + "-fx-background-radius: 6px;"
                        + "-fx-padding: 9px 18px;"
        );

        // =================================================
        // Live name validation
        // =================================================

        nameField.textProperty().addListener(
                (observable, previous, current) -> {

                    characterCount.setText(
                            current.strip().length()
                                    + " / "
                                    + LeaderboardEntry.MAX_NAME_LENGTH
                    );

                    boolean valid = validateName(
                            result,
                            current,
                            validationMessage
                    );

                    saveButton.setDisable(
                            !valid || submission.isSubmitted()
                    );
                }
        );

        // =================================================
        // Save qualified score
        // =================================================

        saveButton.addEventFilter(
                ActionEvent.ACTION,
                event -> {

                    if (submission.isSubmitted()) {
                        event.consume();
                        return;
                    }

                    if (!validateName(
                            result,
                            nameField.getText(),
                            validationMessage)) {

                        event.consume();
                        return;
                    }

                    try {

                        boolean saved = submission.submit(
                                nameField.getText()
                        );

                        if (!saved) {

                            event.consume();

                            showValidationMessage(
                                    validationMessage,
                                    "Your score no longer qualifies. "
                                            + "Select Skip to continue."
                            );
                        }

                    } catch (IOException
                             | SecurityException exception) {

                        event.consume();

                        showValidationMessage(
                                validationMessage,
                                "Unable to save the leaderboard. "
                                        + "Try again or select Skip."
                        );

                    } catch (IllegalArgumentException exception) {

                        event.consume();

                        showValidationMessage(
                                validationMessage,
                                exception.getMessage()
                        );
                    }
                }
        );

        dialog.setOnShown(event ->
                Platform.runLater(nameField::requestFocus)
        );

        return dialog;
    }

    // =====================================================
    // Score card
    // =====================================================

    /**
     * Creates a graphical card presenting a gameplay statistic.
     *
     * @param title the descriptive statistic heading
     * @param value the formatted statistic value
     * @return the styled statistic container
     */
    private static VBox createStatCard(
            String title,
            String value) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 10px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #526354;"
        );

        Label valueLabel = new Label(value);

        valueLabel.setStyle(
                "-fx-font-size: 28px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #287343;"
        );

        VBox card = new VBox(
                5,
                titleLabel,
                valueLabel
        );

        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(14));
        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-background-color: white;"
                        + "-fx-background-radius: 8px;"
                        + "-fx-border-color: #d4dfd0;"
                        + "-fx-border-radius: 8px;"
        );

        return card;
    }

    // =====================================================
    // Name validation
    // =====================================================

    /**
     * Validates a proposed player name using the leaderboard model.
     *
     * <p>Attempts to construct a leaderboard entry from the
     * completed result and proposed name. This reuses the
     * model's validation rules rather than duplicating them
     * in the graphical interface.</p>
     *
     * <p>Successful validation clears the error message.
     * An argument validation failure displays the model's
     * explanatory exception message.</p>
     *
     * @param result the completed gameplay result
     * @param name the proposed player name
     * @param validationMessage the label displaying validation feedback
     * @return {@code true} if entry construction succeeds;
     *         otherwise {@code false}
     */
    private static boolean validateName(
            CompletedScore result,
            String name,
            Label validationMessage) {

        try {

            result.toEntry(name);

            validationMessage.setVisible(false);
            validationMessage.setText("");

            return true;

        } catch (IllegalArgumentException exception) {

            showValidationMessage(
                    validationMessage,
                    exception.getMessage()
            );

            return false;
        }
    }

    /**
     * Displays an explanatory validation or submission error.
     *
     * @param label the graphical label receiving the message
     * @param message the explanatory feedback
     */
    private static void showValidationMessage(
            Label label,
            String message) {

        label.setText(message);
        label.setVisible(true);
    }
}