package com.comp2042.view;

import com.comp2042.model.powerup.CoinType;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.util.ResourceLoader;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.Locale;

/**
 * F14 - Displays a compact reference guide
 * for coins and their associated effects.
 *
 * <p>Coin entries are generated using {@link CoinType}.
 * Each entry displays the original coin image, name,
 * score value and a short description of its effect.</p>
 *
 * <p>Timed effect durations and the Slow Motion speed
 * modifier are obtained from {@link PowerUpType},
 * avoiding duplicated numerical effect definitions.</p>
 *
 * <p>When power-ups are disabled, only the Normal Coin
 * is displayed, together with an explanatory message.</p>
 *
 * <p>This guide is informational and does not activate
 * effects, modify scores or generate collectible coins.</p>
 *
 * @see CoinType
 * @see PowerUpType
 * @see GameplayBoardPane
 */
public final class CoinGuideView extends VBox {

    /** Minimum sidebar width required by the responsive layout. */
    public static final double MIN_WIDTH = 120.0;

    /** Maximum preferred width of the coin guide. */
    public static final double MAX_WIDTH = 160.0;

    /** Maximum displayed width and height of each coin icon. */
    private static final double ICON_SIZE = 18.0;

    /**
     * Creates a coin reference guide for the selected configuration.
     *
     * <p>Configures the guide's appearance and generates
     * an entry for every supported coin type when
     * power-ups are enabled.</p>
     *
     * <p>When power-ups are disabled, only the Normal Coin
     * entry is generated and a message explains the
     * configuration restriction.</p>
     *
     * <p>The guide does not accept mouse interaction
     * or participate in focus traversal.</p>
     *
     * @param powerUpsEnabled whether special coins are enabled
     */
    public CoinGuideView(boolean powerUpsEnabled) {

        setId("gameplay-coin-guide");

        getStyleClass().add("gameplay-guide");

        setStyle("-fx-background-radius: 8px;");

        setAlignment(Pos.TOP_LEFT);

        setPadding(new Insets(10));

        setSpacing(8);

        setMinWidth(0);

        setPrefWidth(MAX_WIDTH);

        setMaxWidth(MAX_WIDTH);

        // The guide must not interfere with gameplay input.

        setMouseTransparent(true);

        setFocusTraversable(false);

        Label heading = new Label("COIN GUIDE");

        heading.getStyleClass().add(
                "gameplay-guide-title"
        );

        heading.setFont(
                Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        13
                )
        );

        heading.setWrapText(true);

        heading.setMinWidth(0);

        getChildren().add(heading);

        // F14 - Generate the guide using existing
        // coin definitions.

        for (CoinType coinType : CoinType.values()) {

            if (powerUpsEnabled
                    || coinType == CoinType.NORMAL) {

                getChildren().add(
                        createCoinEntry(coinType)
                );
            }
        }

        if (!powerUpsEnabled) {

            Label disabledLabel =
                    new Label(
                            "Power-ups are disabled "
                                    + "in this game."
                    );

            disabledLabel.getStyleClass().add(
                    "gameplay-guide-description"
            );

            disabledLabel.setFont(
                    Font.font("Arial", 11)
            );

            disabledLabel.setWrapText(true);

            disabledLabel.setMinWidth(0);

            getChildren().add(disabledLabel);
        }
    }

    /**
     * Creates one coin reference entry using
     * the original image resource.
     *
     * <p>The image is loaded using the resource path
     * defined by the coin type. Its original proportions
     * are preserved within the configured icon dimensions.</p>
     *
     * <p>The title combines the user-facing coin name
     * with its actual score value. The description
     * explains the associated gameplay effect.</p>
     *
     * <p>Stable graphical component identifiers are
     * generated from the coin type using locale-independent
     * lowercase conversion.</p>
     *
     * @param coinType the coin type represented by the entry
     * @return a horizontal container holding the coin icon
     *         and its reference information
     */
    private HBox createCoinEntry(CoinType coinType) {

        String entryId =
                "coin-guide-"
                        + coinType.name()
                        .toLowerCase(Locale.ROOT);

        ImageView icon =
                new ImageView(
                        ResourceLoader.loadImage(
                                coinType.getImagePath()
                        )
                );

        icon.setId(entryId + "-image");

        icon.setFitWidth(ICON_SIZE);

        icon.setFitHeight(ICON_SIZE);

        icon.setPreserveRatio(true);

        // Display the coin name and actual score value.

        Label nameLabel = new Label(

                coinName(coinType)
                        + " (+"
                        + coinType.getPoints()
                        + " pts)"
        );

        nameLabel.setId(entryId + "-title");

        nameLabel.getStyleClass().add(
                "gameplay-guide-title"
        );

        nameLabel.setFont(
                Font.font(
                        "Arial",
                        FontWeight.BOLD,
                        11
                )
        );

        nameLabel.setWrapText(true);

        nameLabel.setMinWidth(0);

        nameLabel.setMaxWidth(Double.MAX_VALUE);

        // Display a compact description of the effect.

        Label effectLabel =
                new Label(
                        coinDescription(coinType)
                );

        effectLabel.setId(entryId + "-effect");

        effectLabel.getStyleClass().add(
                "gameplay-guide-description"
        );

        effectLabel.setFont(
                Font.font("Arial", 11)
        );

        effectLabel.setWrapText(true);

        effectLabel.setMinWidth(0);

        effectLabel.setMaxWidth(Double.MAX_VALUE);

        VBox information = new VBox(
                2,
                nameLabel,
                effectLabel
        );

        information.setMinWidth(0);

        information.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                information,
                Priority.ALWAYS
        );

        HBox entry = new HBox(
                6,
                icon,
                information
        );

        entry.setId(entryId);

        entry.setAlignment(Pos.TOP_LEFT);

        entry.setMinWidth(0);

        return entry;
    }

    /**
     * Returns the user-facing name of a coin.
     *
     * <p>Maps internal enum constants to readable labels
     * suitable for the compact gameplay reference.</p>
     *
     * @param coinType the coin type whose name is required
     * @return the corresponding display name
     * @throws NullPointerException if the coin type is null
     */
    private String coinName(CoinType coinType) {

        return switch (coinType) {

            case NORMAL -> "Normal";

            case GOLD -> "Gold";

            case RAINBOW -> "Rainbow";

            case BLUE -> "Blue";

            case SILVER -> "Silver";

            case SHIELD -> "Shield";

            case SLOW_MOTION -> "Slow Motion";
        };
    }

    /**
     * F14 - Reuse the existing power-up configuration
     * to avoid duplicating durations and modifiers.
     *
     * <p>Returns a compact explanation of the effect
     * associated with the requested coin.</p>
     *
     * <p>Timed effect descriptions obtain their duration
     * from the corresponding power-up definition.
     * The Slow Motion percentage is derived from the
     * configured movement-rate multiplier and rounded
     * to the nearest whole percentage point.</p>
     *
     * @param coinType the coin type whose effect is described
     * @return the user-facing effect description
     * @throws NullPointerException if the coin type is null
     */
    private String coinDescription(
            CoinType coinType) {

        return switch (coinType) {

            case NORMAL ->
                    "Normal score";

            case GOLD ->
                    "Extra score";

            case RAINBOW ->
                    "Speed boost · "
                            + duration(
                            PowerUpType.RAINBOW
                    );

            case BLUE ->
                    "Border wrap · "
                            + duration(
                            PowerUpType.GHOST
                    );

            case SILVER ->
                    "Adds obstacles";

            case SHIELD ->
                    "One-hit protection · "
                            + duration(
                            PowerUpType.SHIELD
                    );

            case SLOW_MOTION ->

                    Math.round(
                            (1.0
                                    - PowerUpType
                                    .SLOW_MOTION_SPEED_MULTIPLIER)
                                    * 100
                    )

                            + "% slower · "

                            + duration(
                            PowerUpType.SLOW_MOTION
                    );
        };
    }

    /**
     * Formats a power-up's configured duration.
     *
     * <p>The full configured duration is converted into
     * whole seconds and followed by the letter s.</p>
     *
     * @param type the power-up whose duration is required
     * @return the formatted duration in seconds
     * @throws NullPointerException if the power-up type is null
     */
    private String duration(PowerUpType type) {

        return type.getDuration().toSeconds() + "s";
    }
}