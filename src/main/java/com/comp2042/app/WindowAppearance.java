package com.comp2042.app;

import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.stage.Stage;

import java.util.Objects;

/**
 * Utility for maintaining consistent application window appearance.
 *
 * <p>Copies the title and icons from the main-menu stage
 * to the gameplay stage.</p>
 *
 * <p>When the main-menu stage has no valid title or icon,
 * the application defaults are applied before copying.</p>
 *
 * <p>This utility does not modify window dimensions,
 * resizing behaviour or scene contents.</p>
 *
 * @see ViewManager
 * @see GameResources
 */
public final class WindowAppearance {

    /** Fallback title used when the source title is absent or blank. */
    private static final String DEFAULT_TITLE =
            "Snake Game";

    /**
     * Prevents instantiation of this utility class.
     */
    private WindowAppearance() {
    }

    /**
     * Copies application window appearance from one stage to another.
     *
     * <p>Uses the default application title when the
     * source stage has a null or blank title.</p>
     *
     * <p>Loads the centralised application icon when
     * the source stage has no icons.</p>
     *
     * <p>The destination stage's existing icon collection
     * is replaced by the source stage's icons.</p>
     *
     * @param primaryStage the source main-menu stage
     * @param gameStage the destination gameplay stage
     * @throws NullPointerException if either stage is null
     */
    public static void applyFrom(
            Stage primaryStage,
            Stage gameStage) {

        Objects.requireNonNull(
                primaryStage,
                "Primary stage must not be null"
        );

        Objects.requireNonNull(
                gameStage,
                "Game stage must not be null"
        );

        String title =
                primaryStage.getTitle();

        if (title == null || title.isBlank()) {

            title = DEFAULT_TITLE;

            primaryStage.setTitle(title);
        }

        gameStage.setTitle(title);

        // R15 - Centralised application icon.
        if (primaryStage.getIcons().isEmpty()) {

            primaryStage.getIcons().add(
                    ResourceLoader.loadImage(
                            GameResources.APPLICATION_ICON
                    )
            );
        }

        gameStage.getIcons().setAll(
                primaryStage.getIcons()
        );
    }
}