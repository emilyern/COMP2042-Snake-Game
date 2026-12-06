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

/**
 * Manages the How to Play screen and instructional navigation.
 *
 * <p>Instructions are organised into four topics: controls,
 * game modes, power-ups and gameplay rules.</p>
 *
 * <p>Instructional content is obtained from
 * {@link GameInstructions}, separating the instructional
 * model from its JavaFX presentation.</p>
 *
 * <p>The controller generates instructional cards,
 * updates the selected topic's visual state and resets
 * the scroll position whenever a topic is rendered.</p>
 *
 * <p>Selection and back-navigation callbacks can be
 * configured independently of the graphical components
 * to support unit testing.</p>
 *
 * @see GameInstructions
 * @see InstructionTopic
 * @see ResourceLoader
 * @see MainMenuController
 */
public final class InstructionsController {

    /** Button selecting keyboard control instructions. */
    @FXML
    private Button controlsButton;

    /** Button selecting game mode instructions. */
    @FXML
    private Button gameModesButton;

    /** Button selecting coin and power-up instructions. */
    @FXML
    private Button powerUpsButton;

    /** Button selecting general gameplay rules. */
    @FXML
    private Button rulesButton;

    /** Container holding the currently displayed instructions. */
    @FXML
    private VBox instructionContent;

    /** Scrollable container displaying the instructional content. */
    @FXML
    private ScrollPane instructionScrollPane;

    /** Callback receiving the requested instructional topic. */
    private Consumer<InstructionTopic> topicSelectionAction;

    /** Operation returning to the preceding menu. */
    private Runnable backAction;

    /** Currently selected topic, initially the default topic. */
    private InstructionTopic selectedTopic =
            GameInstructions.defaultTopic();

    // =====================================================
    // Configuration
    // =====================================================

    /**
     * Configures the controller for normal graphical operation.
     *
     * <p>The controller's rendering method is registered
     * as the topic-selection callback. The default
     * instructional topic is selected immediately.</p>
     *
     * <p>The associated FXML components must have been
     * injected before this method is called.</p>
     *
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if the back action is null
     */
    public void configure(Runnable backAction) {

        configure(
                this::renderTopic,
                backAction
        );
    }

    // Package-private configuration for independent testing.

    /**
     * Configures topic selection and back navigation
     * using supplied callbacks.
     *
     * <p>Both callbacks are validated before assignment.
     * The default topic is then selected using the
     * configured topic-selection operation.</p>
     *
     * <p>This package-private overload supports testing
     * without rendering JavaFX instructional components.</p>
     *
     * @param topicSelectionAction the callback receiving
     *                             the selected topic
     * @param backAction the operation returning to the preceding menu
     * @throws NullPointerException if either callback is null
     */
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

    /**
     * Selects the keyboard controls instructional topic.
     *
     * @throws IllegalStateException if topic selection
     *         has not been configured
     */
    @FXML
    public void handleControls() {

        selectTopic(
                InstructionTopic.CONTROLS
        );
    }

    /**
     * Selects the game modes instructional topic.
     *
     * @throws IllegalStateException if topic selection
     *         has not been configured
     */
    @FXML
    public void handleGameModes() {

        selectTopic(
                InstructionTopic.GAME_MODES
        );
    }

    /**
     * Selects the coin and power-up instructional topic.
     *
     * @throws IllegalStateException if topic selection
     *         has not been configured
     */
    @FXML
    public void handlePowerUps() {

        selectTopic(
                InstructionTopic.POWER_UPS
        );
    }

    /**
     * Selects the general gameplay rules instructional topic.
     *
     * @throws IllegalStateException if topic selection
     *         has not been configured
     */
    @FXML
    public void handleRules() {

        selectTopic(
                InstructionTopic.RULES
        );
    }

    /**
     * Executes the configured back-navigation action.
     *
     * @throws IllegalStateException if the back action
     *         has not been configured
     */
    @FXML
    public void handleBack() {

        if (backAction == null) {

            throw new IllegalStateException(
                    "Instructions controller is not configured"
            );
        }

        backAction.run();
    }

    /**
     * Selects and processes the requested instructional topic.
     *
     * <p>The configured callback is executed before the
     * selected topic field is updated. If the callback
     * throws an exception, the field retains its previous value.</p>
     *
     * @param topic the instructional topic to select
     * @throws IllegalStateException if topic selection
     *         has not been configured
     */
    private void selectTopic(InstructionTopic topic) {

        if (topicSelectionAction == null) {

            throw new IllegalStateException(
                    "Instructions controller is not configured"
            );
        }

        topicSelectionAction.accept(topic);

        selectedTopic = topic;
    }

    /**
     * Returns the currently selected instructional topic.
     *
     * @return the selected topic
     */
    public InstructionTopic getSelectedTopic() {

        return selectedTopic;
    }

    // =====================================================
    // Instruction presentation
    // =====================================================

    /**
     * Rebuilds the instructional content for the requested topic.
     *
     * <p>Previously displayed content is removed and
     * the visual state of the topic buttons is updated.</p>
     *
     * <p>The controls topic additionally displays a
     * keyboard illustration. Instruction entries are
     * obtained from {@link GameInstructions} and
     * converted into graphical cards.</p>
     *
     * <p>The vertical scroll position is reset to its
     * minimum value after rendering.</p>
     *
     * @param topic the instructional topic to render
     */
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

    /**
     * Updates the selected CSS pseudo-class on all topic buttons.
     *
     * <p>Only the button corresponding to the requested
     * topic receives the active selected state.</p>
     *
     * <p>The visual appearance of this state is defined
     * by the associated stylesheet rather than directly
     * assigned within this method.</p>
     *
     * @param topic the currently requested instructional topic
     */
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

    /**
     * Creates an illustration of the arrow-key movement controls.
     *
     * <p>The illustration contains a heading and four
     * labels arranged to represent the physical layout
     * of the directional arrow keys.</p>
     *
     * <p>The key labels are informational components
     * and do not generate gameplay movement commands.</p>
     *
     * @return a vertical container holding the keyboard illustration
     */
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

    /**
     * Creates a styled keyboard key label.
     *
     * <p>The label uses centred alignment, a minimum size
     * and a shared CSS class for consistent appearance.</p>
     *
     * @param text the key symbol or text to display
     * @return the configured JavaFX key label
     */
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

    /**
     * Creates a graphical card from an instructional entry.
     *
     * <p>The card displays a title and a description,
     * both configured to wrap when necessary. The text
     * container is allowed to grow horizontally to
     * accommodate the available display space.</p>
     *
     * <p>When the entry includes an image resource path,
     * its image is loaded through {@link ResourceLoader}
     * and displayed alongside the text.</p>
     *
     * <p>The image retains its original aspect ratio and
     * uses disabled smoothing to preserve the appearance
     * of the existing pixel-based graphics.</p>
     *
     * @param entry the instructional content to display
     * @return a horizontal container representing
     *         the completed instruction card
     */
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