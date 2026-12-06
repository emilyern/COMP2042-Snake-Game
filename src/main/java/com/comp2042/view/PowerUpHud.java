package com.comp2042.view;

import com.comp2042.model.powerup.ActivePowerUp;
import com.comp2042.model.powerup.PowerUpSnapshot;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

// F06 - Display immutable power-up state.

/**
 * Presents active timed power-ups during gameplay.
 *
 * <p>F06 - Displays the name, remaining duration and
 * graphical remaining-time proportion of each active effect.</p>
 *
 * <p>Receives immutable {@link PowerUpSnapshot} objects
 * rather than directly accessing mutable power-up managers
 * or controlling gameplay countdowns.</p>
 *
 * <p>Graphical effect cards are created once and reused
 * throughout gameplay. Only cards representing currently
 * active effects are included in the visible display.</p>
 *
 * <p>Identical snapshots are ignored to avoid unnecessary
 * presentation updates. The graphical child list is replaced
 * only when the active card collection changes.</p>
 *
 * <p>When no effects are active, an informational label
 * is displayed instead of the effect cards.</p>
 *
 * <p>This class does not activate, expire or modify
 * gameplay effects.</p>
 *
 * @see PowerUpSnapshot
 * @see ActivePowerUp
 * @see PowerUpType
 * @see GameView
 */
public final class PowerUpHud {

    /** Reserved height of the active power-up display in pixels. */
    public static final double HEIGHT = 76.0;

    /** Main vertical container holding the power-up display. */
    private final VBox container = new VBox(4);

    /** Horizontal container holding currently active effect cards. */
    private final HBox cards = new HBox(6);

    /** Informational label displayed when no effects are active. */
    private final Label emptyLabel =
            new Label("No active power-ups");

    /**
     * Reusable graphical cards indexed by their power-up types.
     *
     * <p>An enum-based map provides one reusable card for
     * each supported timed effect.</p>
     */
    private final Map<PowerUpType, EffectCard> effectCards =
            new EnumMap<>(PowerUpType.class);

    /**
     * Most recently displayed power-up snapshot.
     *
     * <p>Used to detect unchanged presentation state and
     * avoid redundant graphical updates.</p>
     */
    private PowerUpSnapshot lastSnapshot;

    /**
     * Creates the active power-up HUD.
     *
     * <p>Initialises the graphical container, shared
     * stylesheet, heading and empty-state message.</p>
     *
     * <p>Creates one reusable effect card for every
     * supported {@link PowerUpType}. Cards are added
     * to the active display when their corresponding
     * effects appear in a snapshot.</p>
     *
     * <p>The HUD occupies a fixed vertical height
     * and does not intercept mouse interaction.</p>
     *
     * <p>The initial presentation represents an empty
     * active power-up snapshot.</p>
     */
    public PowerUpHud() {

        container.setId("power-up-hud");

        container.getStyleClass().add("power-up-hud");

        container.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.POWER_UP_HUD_STYLESHEET
                ).toExternalForm()
        );

        container.setMinHeight(HEIGHT);
        container.setPrefHeight(HEIGHT);
        container.setMaxHeight(HEIGHT);

        container.setMinWidth(0);
        container.setMouseTransparent(true);

        Label heading =
                new Label("ACTIVE POWER-UPS");

        heading.getStyleClass().add(
                "power-up-heading"
        );

        emptyLabel.setId("power-up-empty");

        emptyLabel.getStyleClass().add(
                "power-up-empty"
        );

        cards.setId("power-up-cards");

        cards.setAlignment(Pos.CENTER_LEFT);

        cards.setMinWidth(0);

        // Create reusable effect cards.

        for (PowerUpType type : PowerUpType.values()) {

            EffectCard card =
                    new EffectCard(type);

            effectCards.put(type, card);

            HBox.setHgrow(
                    card,
                    Priority.ALWAYS
            );
        }

        StackPane content = new StackPane(
                emptyLabel,
                cards
        );

        content.setMinWidth(0);

        StackPane.setAlignment(
                emptyLabel,
                Pos.CENTER_LEFT
        );

        container.getChildren().addAll(
                heading,
                content
        );

        VBox.setVgrow(
                content,
                Priority.ALWAYS
        );

        update(
                new PowerUpSnapshot(List.of())
        );
    }

    /**
     * Updates the graphical display using an immutable snapshot.
     *
     * <p>If the supplied snapshot is equal to the previously
     * displayed snapshot, no presentation changes are made.</p>
     *
     * <p>Otherwise, each active effect is mapped to its
     * reusable graphical card. The card's countdown label
     * and remaining-time progress bar are refreshed.</p>
     *
     * <p>The active card collection follows the iteration
     * order of the supplied snapshot. The graphical children
     * are replaced only when the card collection changes.</p>
     *
     * <p>The active card container and empty-state label
     * are displayed exclusively. Hidden components are
     * also excluded from managed layout calculations.</p>
     *
     * <p>The supplied snapshot becomes the reference
     * for the next presentation update.</p>
     *
     * @param snapshot the immutable current active power-up state
     * @throws NullPointerException if the snapshot is null
     */
    public void update(PowerUpSnapshot snapshot) {

        Objects.requireNonNull(
                snapshot,
                "Power-up snapshot must not be null"
        );

        if (snapshot.equals(lastSnapshot)) {

            return;
        }

        List<EffectCard> activeCards =
                new ArrayList<>();

        for (ActivePowerUp effect : snapshot.effects()) {

            EffectCard card =
                    effectCards.get(effect.type());

            card.update(effect);

            activeCards.add(card);
        }

        if (!cards.getChildren().equals(activeCards)) {

            cards.getChildren().setAll(activeCards);
        }

        boolean hasEffects =
                !activeCards.isEmpty();

        cards.setVisible(hasEffects);
        cards.setManaged(hasEffects);

        emptyLabel.setVisible(!hasEffects);
        emptyLabel.setManaged(!hasEffects);

        lastSnapshot = snapshot;
    }

    /**
     * Clears the displayed active power-up information.
     *
     * <p>Reuses the existing update operation with an
     * empty immutable snapshot.</p>
     *
     * <p>Only graphical presentation is cleared.
     * The underlying gameplay effects are not modified.</p>
     */
    public void clear() {

        update(
                new PowerUpSnapshot(List.of())
        );
    }

    /**
     * Returns the main graphical power-up container.
     *
     * <p>The container can be attached to the appropriate
     * section of the gameplay scene.</p>
     *
     * @return the existing active power-up HUD container
     */
    public VBox getContainer() {

        return container;
    }

    /**
     * Represents a reusable graphical card for one timed effect.
     *
     * <p>Each card displays the effect's name, remaining
     * duration and remaining-time progress bar.</p>
     *
     * <p>Graphical identifiers and style classes are generated
     * from the associated power-up type using locale-independent
     * formatting.</p>
     *
     * <p>The card does not maintain an independent timer.
     * Its displayed values are supplied through immutable
     * {@link ActivePowerUp} objects.</p>
     */
    private static final class EffectCard extends VBox {

        /** Label displaying the remaining duration in seconds. */
        private final Label countdown =
                new Label();

        /** Progress bar displaying the remaining effect proportion. */
        private final ProgressBar progress =
                new ProgressBar();

        /**
         * Creates a reusable card for the specified effect type.
         *
         * <p>Configures the graphical identifier, CSS style
         * classes, readable effect name and countdown components.</p>
         *
         * <p>The effect name is determined from its type.
         * The associated duration and progress are supplied
         * separately through {@link #update(ActivePowerUp)}.</p>
         *
         * <p>Flexible graphical widths allow multiple effect
         * cards to share the available HUD space.</p>
         *
         * @param type the timed power-up represented by the card
         * @throws NullPointerException if the power-up type is null
         */
        private EffectCard(PowerUpType type) {

            super(2);

            String identifier =
                    type.name()
                            .toLowerCase(Locale.ROOT)
                            .replace('_', '-');

            setId("power-up-" + identifier);

            getStyleClass().addAll(
                    "power-up-card",
                    "power-up-card-" + identifier
            );

            setMinWidth(0);
            setPrefWidth(110);
            setMaxWidth(Double.MAX_VALUE);

            setAlignment(Pos.CENTER_LEFT);

            Label name = new Label(
                    switch (type) {
                        case RAINBOW -> "Rainbow";
                        case GHOST -> "Ghost";
                        case SHIELD -> "Shield";
                        case SLOW_MOTION -> "Slow Motion";
                    }
            );

            name.getStyleClass().add(
                    "power-up-name"
            );

            name.setMinWidth(0);
            name.setMaxWidth(Double.MAX_VALUE);

            countdown.setId(
                    "power-up-" + identifier + "-time"
            );

            countdown.getStyleClass().add(
                    "power-up-time"
            );

            progress.setId(
                    "power-up-" + identifier + "-progress"
            );

            progress.setMinWidth(0);
            progress.setMaxWidth(Double.MAX_VALUE);
            progress.setPrefHeight(6);
            progress.setFocusTraversable(false);

            getChildren().addAll(
                    name,
                    countdown,
                    progress
            );
        }

        /**
         * Refreshes the displayed remaining effect duration.
         *
         * <p>The remaining duration is rounded upwards
         * to the nearest tenth of a second before being
         * formatted with one decimal place.</p>
         *
         * <p>Upward rounding avoids displaying zero seconds
         * while a small positive duration remains.</p>
         *
         * <p>The progress bar receives the actual remaining
         * proportion supplied by the active effect, rather
         * than a proportion calculated from the rounded
         * display value.</p>
         *
         * <p>Locale-independent formatting ensures a
         * consistent decimal separator in the countdown.</p>
         *
         * @param effect the immutable state of the active effect
         */
        private void update(ActivePowerUp effect) {

            double displayedSeconds =
                    Math.ceil(
                            effect.remainingSeconds() * 10.0
                    ) / 10.0;

            countdown.setText(
                    String.format(
                            Locale.ROOT,
                            "%.1fs",
                            displayedSeconds
                    )
            );

            progress.setProgress(
                    effect.remainingFraction()
            );
        }
    }
}