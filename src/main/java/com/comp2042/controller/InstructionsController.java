package com.comp2042.controller;

import com.comp2042.model.GameInstructions;
import com.comp2042.model.InstructionTopic;

import com.comp2042.util.ResourceLoader;

import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Pos;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;

import javafx.scene.image.ImageView;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Objects;
import java.util.function.Consumer;

public final class InstructionsController {

    @FXML
    private Button controlsButton;

    @FXML
    private Button gameModesButton;

    @FXML
    private Button powerUpsButton;

    @FXML
    private Button rulesButton;

    @FXML
    private VBox instructionContent;

    @FXML
    private ScrollPane instructionScrollPane;

    private Consumer<InstructionTopic> topicSelectionAction;

    private Runnable backAction;

    private InstructionTopic selectedTopic =
            GameInstructions.defaultTopic();

    // =====================================================
    // Configuration
    // =====================================================

    public void configure(Runnable backAction) {

        configure(
                this::renderTopic,
                backAction
        );
    }

    // Package-private configuration for independent testing.
    void configure(
            Consumer<InstructionTopic> topicSelectionAction,
            Runnable backAction) {

        Objects.requireNonNull(
                topicSelectionAction,
                "Topic selection action must not be null"
        );

        Objects.requireNonNull(
                backAction,
                "Back action must not be null"
        );

        this.topicSelectionAction =
                topicSelectionAction;

        this.backAction =
                backAction;

        selectTopic(
                GameInstructions.defaultTopic()
        );
    }

    // =====================================================
    // Instruction tab handlers
    // =====================================================

    @FXML
    public void handleControls() {

        selectTopic(
                InstructionTopic.CONTROLS
        );
    }

    @FXML
    public void handleGameModes() {

        selectTopic(
                InstructionTopic.GAME_MODES
        );
    }

    @FXML
    public void handlePowerUps() {

        selectTopic(
                InstructionTopic.POWER_UPS
        );
    }

    @FXML
    public void handleRules() {

        selectTopic(
                InstructionTopic.RULES
        );
    }

    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Instructions controller is not configured"
            );
        }

        backAction.run();
    }

    private void selectTopic(InstructionTopic topic) {

        if (topicSelectionAction == null) {

            throw new IllegalStateException(
                    "Instructions controller is not configured"
            );
        }

        topicSelectionAction.accept(topic);

        selectedTopic = topic;
    }

    public InstructionTopic getSelectedTopic() {

        return selectedTopic;
    }

    // =====================================================
    // Instruction presentation
    // =====================================================

    private void renderTopic(InstructionTopic topic) {

        instructionContent.getChildren().clear();

        updateSelectedTab(topic);

        if (topic == InstructionTopic.CONTROLS) {

            instructionContent.getChildren().add(
                    createKeyboardIllustration()
            );
        }

        for (GameInstructions.Entry entry
                : GameInstructions.getEntries(topic)) {

            instructionContent.getChildren().add(
                    createInstructionCard(entry)
            );
        }

        instructionScrollPane.setVvalue(0);
    }

    private void updateSelectedTab(
            InstructionTopic topic) {

        PseudoClass selected =
                PseudoClass.getPseudoClass("selected");

        controlsButton.pseudoClassStateChanged(
                selected,
                topic == InstructionTopic.CONTROLS
        );

        gameModesButton.pseudoClassStateChanged(
                selected,
                topic == InstructionTopic.GAME_MODES
        );

        powerUpsButton.pseudoClassStateChanged(
                selected,
                topic == InstructionTopic.POWER_UPS
        );

        rulesButton.pseudoClassStateChanged(
                selected,
                topic == InstructionTopic.RULES
        );
    }

    // =====================================================
    // Keyboard illustration
    // =====================================================

    private VBox createKeyboardIllustration() {

        Label heading =
                new Label("Movement Controls");

        heading.getStyleClass().add(
                "keyboard-heading"
        );

        GridPane keyboard = new GridPane();

        keyboard.setAlignment(Pos.CENTER);

        keyboard.setHgap(6);

        keyboard.setVgap(6);

        keyboard.add(
                createKeyLabel("↑"),
                1,
                0
        );

        keyboard.add(
                createKeyLabel("←"),
                0,
                1
        );

        keyboard.add(
                createKeyLabel("↓"),
                1,
                1
        );

        keyboard.add(
                createKeyLabel("→"),
                2,
                1
        );

        VBox illustration =
                new VBox(12, heading, keyboard);

        illustration.setAlignment(Pos.CENTER);

        illustration.getStyleClass().add(
                "keyboard-illustration"
        );

        return illustration;
    }

    private Label createKeyLabel(String text) {

        Label key = new Label(text);

        key.setAlignment(Pos.CENTER);

        key.setMinSize(42, 42);

        key.getStyleClass().add(
                "keyboard-key"
        );

        return key;
    }

    // =====================================================
    // Instruction cards
    // =====================================================

    private HBox createInstructionCard(
            GameInstructions.Entry entry) {

        Label title = new Label(entry.title());

        title.getStyleClass().add(
                "instruction-card-title"
        );

        title.setWrapText(true);

        Label description =
                new Label(entry.description());

        description.getStyleClass().add(
                "instruction-card-description"
        );

        description.setWrapText(true);

        VBox textContent =
                new VBox(5, title, description);

        textContent.setMinWidth(0);

        HBox.setHgrow(
                textContent,
                Priority.ALWAYS
        );

        HBox card = new HBox(14);

        card.setAlignment(Pos.CENTER_LEFT);

        card.getStyleClass().add(
                "instruction-card"
        );

        if (entry.imagePath() != null) {

            ImageView coinImage = new ImageView(
                    ResourceLoader.loadImage(
                            entry.imagePath()
                    )
            );

            coinImage.setFitWidth(42);

            coinImage.setFitHeight(42);

            coinImage.setPreserveRatio(true);

            coinImage.setSmooth(false);

            card.getChildren().add(coinImage);
        }

        card.getChildren().add(textContent);

        return card;
    }
}