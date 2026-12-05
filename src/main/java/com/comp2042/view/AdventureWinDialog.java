package com.comp2042.view;

import com.comp2042.model.level.LevelConfig;
import com.comp2042.model.level.LevelRepository;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;

public final class AdventureWinDialog {

    private AdventureWinDialog() {
    }

    public static void show(
            Stage owner,
            LevelConfig level,
            int collectedCoins,
            int finalScore,
            IntConsumer playLevelAction,
            Runnable levelSelectionAction,
            Runnable mainMenuAction) {

        Objects.requireNonNull(owner);
        Objects.requireNonNull(level);
        Objects.requireNonNull(playLevelAction);
        Objects.requireNonNull(levelSelectionAction);
        Objects.requireNonNull(mainMenuAction);

        int levelNumber = level.levelNumber();

        boolean finalLevel =
                LevelRepository.isFinalLevel(levelNumber);

        // =====================================================
        // Navigation buttons
        // =====================================================

        ButtonType nextLevelButton =
                new ButtonType(
                        "Next Level",
                        ButtonBar.ButtonData.OK_DONE
                );

        ButtonType replayButton =
                new ButtonType(
                        "Replay Level",
                        ButtonBar.ButtonData.OTHER
                );

        ButtonType levelSelectionButton =
                new ButtonType(
                        "Level Selection",
                        ButtonBar.ButtonData.OTHER
                );

        ButtonType mainMenuButton =
                new ButtonType(
                        "Main Menu",
                        ButtonBar.ButtonData.CANCEL_CLOSE
                );

        List<ButtonType> availableButtons =
                new ArrayList<>();

        if (!finalLevel) {

            availableButtons.add(nextLevelButton);
        }

        availableButtons.add(replayButton);

        availableButtons.add(levelSelectionButton);

        availableButtons.add(mainMenuButton);

        // =====================================================
        // Winning dialog
        // =====================================================

        Alert alert =
                new Alert(Alert.AlertType.INFORMATION);

        alert.initOwner(owner);

        alert.setTitle("Snake Game");

        alert.setHeaderText("YOU WIN!");

        String message;

        if (finalLevel) {

            message = """
                    ADVENTURE COMPLETED!

                    Congratulations!
                    You have completed all Adventure levels.

                    Level: %d - %s

                    Coins collected: %d / %d

                    Final score: %d
                    """.formatted(
                    levelNumber,
                    level.name(),
                    collectedCoins,
                    level.coinTarget(),
                    finalScore
            );

        } else {

            message = """
                    Level %d - %s Completed!

                    Coins collected: %d / %d

                    Final score: %d

                    Level %d is unlocked!
                    """.formatted(
                    levelNumber,
                    level.name(),
                    collectedCoins,
                    level.coinTarget(),
                    finalScore,
                    levelNumber + 1
            );
        }

        alert.setContentText(message);

        alert.getButtonTypes().setAll(
                availableButtons
        );

        alert.getDialogPane().setPrefWidth(540);

        // =====================================================
        // Display and process the selected action
        // =====================================================

        ButtonType selectedAction =
                alert.showAndWait()
                        .orElse(mainMenuButton);

        if (selectedAction == nextLevelButton
                && !finalLevel) {

            playLevelAction.accept(
                    levelNumber + 1
            );

        } else if (selectedAction == replayButton) {

            playLevelAction.accept(
                    levelNumber
            );

        } else if (selectedAction
                == levelSelectionButton) {

            levelSelectionAction.run();

        } else {

            mainMenuAction.run();
        }
    }
}