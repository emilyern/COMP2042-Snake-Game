package com.comp2042.app;

import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.logging.Logger;

public class ViewManager {

    private static final Logger LOGGER =
            GameLogger.getLogger(ViewManager.class);

    private final Stage primaryStage =
            new Stage();

    private Stage gameStage;

    private final Image snakeLogo =
            ResourceLoader.loadImage(
                    GameResources.APPLICATION_ICON
            );

    // F14 - Load the shared theme resource once.
    private final String themeStylesheet =
            ResourceLoader.requireUrl(
                    GameResources.BEIGE_THEME_STYLESHEET
            ).toExternalForm();

    public ViewManager() {

        // F14 - Apply the shared theme to every menu scene.
        installTheme(primaryStage);
    }

    // =====================================================
    // Main menu initialisation
    // =====================================================

    public void initialiseMainMenu() {

        AnchorPane menuRoot;

        try {

            FXMLLoader loader = new FXMLLoader(
                    ResourceLoader.requireUrl(
                            GameResources.MAIN_MENU_FXML
                    )
            );

            menuRoot = loader.load();

        } catch (IOException exception) {

            GameLogger.error(
                    LOGGER,
                    "Unable to load main menu FXML: "
                            + GameResources.MAIN_MENU_FXML,
                    exception
            );

            throw new IllegalStateException(
                    "Unable to load main menu FXML",
                    exception
            );
        }

        Scene menuScene =
                new Scene(menuRoot);

        // F02 - Retain the dedicated menu stylesheet.
        menuScene.getStylesheets().add(
                ResourceLoader.requireUrl(
                        GameResources.MAIN_MENU_STYLESHEET
                ).toExternalForm()
        );

        primaryStage.setScene(menuScene);

        primaryStage.setResizable(false);

        primaryStage.getIcons().setAll(snakeLogo);

        primaryStage.setTitle("Snake Game");

        primaryStage.show();

        GameLogger.info(
                LOGGER,
                "Main menu initialised successfully"
        );
    }

    // =====================================================
    // F14 - Shared theme management
    // =====================================================

    /**
     * Applies the shared colour theme whenever the
     * stage displays a different scene.
     *
     * The theme changes colours only and does not
     * modify stage or scene dimensions.
     */
    private void installTheme(Stage stage) {

        stage.sceneProperty().addListener(
                (observable, oldScene, newScene) -> {

                    if (newScene != null) {

                        applyTheme(newScene.getRoot());
                    }
                }
        );

        if (stage.getScene() != null) {

            applyTheme(
                    stage.getScene().getRoot()
            );
        }
    }

    /**
     * Adds the shared theme to a scene root without
     * duplicating the stylesheet.
     */
    private void applyTheme(Parent root) {

        if (!root.getStylesheets()
                .contains(themeStylesheet)) {

            root.getStylesheets().add(
                    themeStylesheet
            );
        }
    }

    // =====================================================
    // Stage access
    // =====================================================

    public Stage getPrimaryStage() {

        return primaryStage;
    }

    public void initGameStage() {

        gameStage = new Stage();

        // F14 - Apply the same theme to gameplay.
        installTheme(gameStage);

        gameStage.setTitle("Snake Game");

        gameStage.getIcons().add(snakeLogo);

        gameStage.setResizable(false);
    }

    public Stage getGameStage() {

        return gameStage;
    }
}