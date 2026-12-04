
package com.comp2042.app;

import com.comp2042.util.ResourceLoader;

import javafx.stage.Stage;

import java.util.Objects;

public final class WindowAppearance {

    private static final String DEFAULT_TITLE =
            "Snake Game";

    private static final String ICON_PATH =
            "/resources/views/res/SnakeLogoWhite.png";

    private WindowAppearance() {
    }

    // R14 - Standardise application-window appearance.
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

        String title = primaryStage.getTitle();

        if (title == null || title.isBlank()) {

            title = DEFAULT_TITLE;

            primaryStage.setTitle(title);
        }

        gameStage.setTitle(title);

        // Load the existing application icon if required.
        if (primaryStage.getIcons().isEmpty()) {

            primaryStage.getIcons().add(
                    ResourceLoader.loadImage(
                            ICON_PATH
                    )
            );
        }

        // Reuse the main-menu icon without duplicates.
        gameStage.getIcons().setAll(
                primaryStage.getIcons()
        );
    }
}
