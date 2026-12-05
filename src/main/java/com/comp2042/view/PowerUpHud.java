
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
public final class PowerUpHud {

    public static final double HEIGHT = 76.0;

    private final VBox container = new VBox(4);

    private final HBox cards = new HBox(6);

    private final Label emptyLabel =
            new Label("No active power-ups");

    private final Map<PowerUpType, EffectCard> effectCards =
            new EnumMap<>(PowerUpType.class);

    private PowerUpSnapshot lastSnapshot;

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

    public void clear() {

        update(
                new PowerUpSnapshot(List.of())
        );
    }

    public VBox getContainer() {

        return container;
    }

    private static final class EffectCard extends VBox {

        private final Label countdown =
                new Label();

        private final ProgressBar progress =
                new ProgressBar();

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
