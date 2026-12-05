package com.comp2042.app;

import com.comp2042.util.FxTestSupport;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import com.comp2042.view.PowerUpHud;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * F14 - Regression tests for the shared beige theme.
 */
class BeigeThemeTest {

    private static final Color BACKGROUND =
            Color.web("#F5F0E6");

    private static final Color PANEL =
            Color.web("#E8DFCF");

    private String themeUrl() {

        return ResourceLoader.requireUrl(
                GameResources.BEIGE_THEME_STYLESHEET
        ).toExternalForm();
    }

    private void assertBackground(
            Region region,
            Color expected) {

        assertNotNull(region.getBackground());

        assertFalse(
                region.getBackground()
                        .getFills()
                        .isEmpty()
        );

        assertEquals(
                expected,
                region.getBackground()
                        .getFills()
                        .getFirst()
                        .getFill()
        );
    }

    // Test 1 - Theme resource availability.

    @Test
    void shouldLocateBeigeThemeStylesheet() {

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.BEIGE_THEME_STYLESHEET
                )
        );
    }

    // Test 2 - Main menu theme.

    @Test
    void shouldApplyThemeToMenuScene()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            ViewManager manager =
                    new ViewManager();

            try {

                BorderPane root =
                        new BorderPane();

                root.getStyleClass().add(
                        "mode-root"
                );

                Scene scene =
                        new Scene(root, 760, 700);

                scene.getStylesheets().add(
                        ResourceLoader.requireUrl(
                                GameResources.GAME_MODE_STYLESHEET
                        ).toExternalForm()
                );

                manager.getPrimaryStage()
                        .setScene(scene);

                root.applyCss();

                assertTrue(
                        root.getStylesheets()
                                .contains(themeUrl())
                );

                assertBackground(
                        root,
                        BACKGROUND
                );

            } finally {

                manager.getPrimaryStage()
                        .close();
            }
        });
    }

    // Test 3 - Navigation preserves theme.

    @Test
    void shouldApplyThemeWhenChangingMenuScenes()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            ViewManager manager =
                    new ViewManager();

            try {

                BorderPane firstRoot =
                        new BorderPane();

                BorderPane secondRoot =
                        new BorderPane();

                Scene firstScene =
                        new Scene(firstRoot);

                Scene secondScene =
                        new Scene(secondRoot);

                manager.getPrimaryStage()
                        .setScene(firstScene);

                manager.getPrimaryStage()
                        .setScene(secondScene);

                assertTrue(
                        firstRoot.getStylesheets()
                                .contains(themeUrl())
                );

                assertTrue(
                        secondRoot.getStylesheets()
                                .contains(themeUrl())
                );

                secondRoot.applyCss();

                assertBackground(
                        secondRoot,
                        BACKGROUND
                );

            } finally {

                manager.getPrimaryStage()
                        .close();
            }
        });
    }

    // Test 4 - Prevent duplicate theme registration.

    @Test
    void shouldNotDuplicateThemeStylesheet()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            ViewManager manager =
                    new ViewManager();

            try {

                BorderPane root =
                        new BorderPane();

                Scene original =
                        new Scene(root);

                Scene other =
                        new Scene(
                                new BorderPane()
                        );

                manager.getPrimaryStage()
                        .setScene(original);

                manager.getPrimaryStage()
                        .setScene(other);

                manager.getPrimaryStage()
                        .setScene(original);

                long themeCount =
                        root.getStylesheets()
                                .stream()
                                .filter(themeUrl()::equals)
                                .count();

                assertEquals(1L, themeCount);

            } finally {

                manager.getPrimaryStage()
                        .close();
            }
        });
    }

    // Test 5 - Gameplay theme and fixed layout dimensions.

    @Test
    void shouldApplyThemeWithoutChangingPreferredSize()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            ViewManager manager =
                    new ViewManager();

            manager.initGameStage();

            try {

                BorderPane root =
                        new BorderPane();

                root.setPrefSize(
                        760,
                        700
                );

                Scene scene =
                        new Scene(
                                root,
                                760,
                                700
                        );

                manager.getGameStage()
                        .setScene(scene);

                root.applyCss();

                assertBackground(
                        root,
                        BACKGROUND
                );

                assertEquals(
                        760.0,
                        root.getPrefWidth()
                );

                assertEquals(
                        700.0,
                        root.getPrefHeight()
                );

                assertFalse(
                        manager.getGameStage()
                                .isResizable()
                );

            } finally {

                manager.getGameStage()
                        .close();

                manager.getPrimaryStage()
                        .close();
            }
        });
    }

    // Test 6 - Power-up panel theme and original height.

    @Test
    void shouldApplyBeigePowerUpPanel()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud =
                    new PowerUpHud();

            StackPane root =
                    new StackPane(
                            hud.getContainer()
                    );

            new Scene(root, 760, 700);

            root.applyCss();

            assertBackground(
                    hud.getContainer(),
                    PANEL
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer()
                            .getPrefHeight()
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer()
                            .getMinHeight()
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer()
                            .getMaxHeight()
            );
        });
    }
}