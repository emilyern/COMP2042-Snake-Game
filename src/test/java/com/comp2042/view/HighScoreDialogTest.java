
package com.comp2042.view;

import com.comp2042.controller.LeaderboardSubmission;

import com.comp2042.model.Difficulty;
import com.comp2042.model.leaderboard.CompletedScore;
import com.comp2042.model.leaderboard.LeaderboardCategory;
import com.comp2042.model.leaderboard.LeaderboardEntry;
import com.comp2042.model.leaderboard.LeaderboardService;

import com.comp2042.persistence.FileLeaderboardRepository;
import com.comp2042.util.FxTestSupport;

import javafx.scene.Scene;

import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import javafx.scene.layout.StackPane;

import javafx.stage.Modality;
import javafx.stage.Stage;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class HighScoreDialogTest {

    private static final LeaderboardCategory CATEGORY =
            LeaderboardCategory.endless(
                    Difficulty.NORMAL
            );

    private static final Instant TIME =
            Instant.parse("2026-12-06T10:00:00Z");

    @TempDir
    Path temporaryDirectory;

    private Path filePath;

    private LeaderboardSubmission submission;

    @BeforeAll
    static void initialiseJavaFX()
            throws Exception {

        FxTestSupport.startToolkit();
    }

    @BeforeEach
    void setUp() {

        filePath =
                temporaryDirectory.resolve(
                        "leaderboard.tsv"
                );

        CompletedScore result =
                new CompletedScore(
                        CATEGORY,
                        150,
                        20,
                        TIME
                );

        LeaderboardService service =
                new LeaderboardService(
                        new FileLeaderboardRepository(
                                filePath
                        )
                );

        submission =
                new LeaderboardSubmission(
                        result,
                        service
                );
    }

    // =====================================================
    // Test helpers
    // =====================================================

    private Stage createOwner() {

        Stage owner = new Stage();

        // F09 - JavaFX dialogs require an owner Scene.

        owner.setScene(
                new Scene(
                        new StackPane(),
                        400,
                        400
                )
        );

        return owner;
    }

    private void withDialog(
            Consumer<Dialog<ButtonType>> action)
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Stage owner = createOwner();

            Dialog<ButtonType> dialog = null;

            try {

                dialog =
                        HighScoreDialog.createDialog(
                                owner,
                                submission
                        );

                action.accept(dialog);

            } finally {

                if (dialog != null) {

                    dialog.close();
                }

                owner.close();
            }
        });
    }

    private TextField nameField(
            Dialog<ButtonType> dialog) {

        TextField field =
                (TextField) dialog.getDialogPane()
                        .getContent()
                        .lookup(
                                "#leaderboard-player-name"
                        );

        assertNotNull(field);

        return field;
    }

    private Button saveButton(
            Dialog<ButtonType> dialog) {

        ButtonType saveType =
                dialog.getDialogPane()
                        .getButtonTypes()
                        .stream()
                        .filter(type ->
                                type.getButtonData()
                                        == ButtonBar.ButtonData.OK_DONE
                        )
                        .findFirst()
                        .orElseThrow();

        Button button =
                (Button) dialog.getDialogPane()
                        .lookupButton(saveType);

        assertNotNull(button);

        return button;
    }

    private Button skipButton(
            Dialog<ButtonType> dialog) {

        ButtonType skipType =
                dialog.getDialogPane()
                        .getButtonTypes()
                        .stream()
                        .filter(type ->
                                type.getButtonData()
                                        == ButtonBar.ButtonData.CANCEL_CLOSE
                        )
                        .findFirst()
                        .orElseThrow();

        Button button =
                (Button) dialog.getDialogPane()
                        .lookupButton(skipType);

        assertNotNull(button);

        return button;
    }

    private Label validationMessage(
            Dialog<ButtonType> dialog) {

        Label label =
                (Label) dialog.getDialogPane()
                        .getContent()
                        .lookup(
                                "#leaderboard-validation-message"
                        );

        assertNotNull(label);

        return label;
    }

    // =====================================================
    // Dialog configuration
    // =====================================================

    // Test 1

    @Test
    void shouldCreateLeaderboardDialog()
            throws Exception {

        withDialog(dialog -> {

            assertEquals(
                    "Leaderboard",
                    dialog.getTitle()
            );

            assertNotNull(
                    dialog.getOwner()
            );

            assertNotNull(
                    dialog.getOwner().getScene()
            );

            assertEquals(
                    Modality.WINDOW_MODAL,
                    dialog.getModality()
            );

            assertEquals(
                    "high-score-dialog",
                    dialog.getDialogPane().getId()
            );

            assertFalse(
                    dialog.isResizable()
            );
        });
    }

    // Test 2

    @Test
    void shouldInitiallyDisableSaveButton()
            throws Exception {

        withDialog(dialog -> {

            assertTrue(
                    nameField(dialog)
                            .getText()
                            .isEmpty()
            );

            assertTrue(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertFalse(
                    skipButton(dialog)
                            .isDisabled()
            );

            assertFalse(
                    validationMessage(dialog)
                            .isVisible()
            );
        });
    }

    // =====================================================
    // Player name validation
    // =====================================================

    // Test 3

    @Test
    void validPlayerNameShouldEnableSaveButton()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("Player One");

            assertFalse(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertFalse(
                    validationMessage(dialog)
                            .isVisible()
            );
        });
    }

    // Test 4

    @Test
    void blankNameShouldDisableSaveButton()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("   ");

            assertTrue(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertTrue(
                    validationMessage(dialog)
                            .isVisible()
            );

            assertTrue(
                    validationMessage(dialog)
                            .getText()
                            .contains("blank")
            );
        });
    }

    // Test 5

    @Test
    void maximumLengthNameShouldBeAccepted()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog).setText(
                    "A".repeat(
                            LeaderboardEntry.MAX_NAME_LENGTH
                    )
            );

            assertFalse(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertFalse(
                    validationMessage(dialog)
                            .isVisible()
            );
        });
    }

    // Test 6

    @Test
    void excessiveNameLengthShouldDisableSaveButton()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog).setText(
                    "A".repeat(
                            LeaderboardEntry.MAX_NAME_LENGTH + 1
                    )
            );

            assertTrue(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertTrue(
                    validationMessage(dialog)
                            .isVisible()
            );

            assertTrue(
                    validationMessage(dialog)
                            .getText()
                            .contains(
                                    String.valueOf(
                                            LeaderboardEntry.MAX_NAME_LENGTH
                                    )
                            )
            );
        });
    }

    // Test 7

    @Test
    void correctingInvalidNameShouldRemoveValidationError()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("   ");

            assertTrue(
                    validationMessage(dialog)
                            .isVisible()
            );

            assertTrue(
                    saveButton(dialog)
                            .isDisabled()
            );

            nameField(dialog)
                    .setText("Valid Player");

            assertFalse(
                    validationMessage(dialog)
                            .isVisible()
            );

            assertFalse(
                    saveButton(dialog)
                            .isDisabled()
            );
        });
    }

    // Test 8

    @Test
    void shouldAcceptUnicodePlayerName()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("小明");

            assertFalse(
                    saveButton(dialog)
                            .isDisabled()
            );

            assertFalse(
                    validationMessage(dialog)
                            .isVisible()
            );
        });
    }

    // =====================================================
    // Submission behaviour
    // =====================================================

    // Test 9

    @Test
    void typingNameShouldNotAutomaticallySaveScore()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("Player One");

            assertFalse(
                    submission.isSubmitted()
            );

            assertFalse(
                    Files.exists(filePath)
            );
        });
    }

    // Test 10

    @Test
    void shouldConfigureSaveAndSkipKeyboardActions()
            throws Exception {

        withDialog(dialog -> {

            assertTrue(
                    saveButton(dialog)
                            .isDefaultButton()
            );

            assertTrue(
                    skipButton(dialog)
                            .isCancelButton()
            );

            assertEquals(
                    "Save Score",
                    saveButton(dialog).getText()
            );

            assertEquals(
                    "Skip",
                    skipButton(dialog).getText()
            );

            assertEquals(
                    2,
                    dialog.getDialogPane()
                            .getButtonTypes()
                            .size()
            );
        });
    }

    // Test 11

    @Test
    void closingWithoutSavingShouldNotCreateLeaderboard()
            throws Exception {

        withDialog(dialog -> {

            nameField(dialog)
                    .setText("Player One");

            dialog.close();

            assertFalse(
                    submission.isSubmitted()
            );

            assertFalse(
                    Files.exists(filePath)
            );
        });
    }

    // =====================================================
    // Dependency validation
    // =====================================================

    // Test 12

    @Test
    void shouldRejectNullSubmission()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            Stage owner = createOwner();

            try {

                assertThrows(
                        NullPointerException.class,
                        () -> HighScoreDialog.createDialog(
                                owner,
                                null
                        )
                );

            } finally {

                owner.close();
            }
        });
    }
}
