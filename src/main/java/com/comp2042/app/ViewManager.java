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

/**
 * Manages the main-menu and gameplay windows of the application.
 *
 * <p>Loads the main-menu FXML layout, configures window
 * properties and exposes the stages used by application
 * navigation and gameplay controllers.</p>
 *
 * <p>R15 - Uses centralised resource definitions and
 * resource-loading utilities.</p>
 *
 * <p>F14 - Applies the shared beige colour theme whenever
 * a managed stage receives a new scene.</p>
 *
 * <p>Instances must be created and used on the
 * JavaFX Application Thread.</p>
 *
 * @see Main
 * @see SceneNavigator
 * @see WindowAppearance
 */
public class ViewManager {

    /** Logger for window initialisation diagnostics. */
    private static final Logger LOGGER =
            GameLogger.getLogger(ViewManager.class);

    /** Stage displaying the main menu and associated screens. */
    private final Stage primaryStage =
            new Stage();

    /** Stage displaying gameplay, or null before initialisation. */
    private Stage gameStage;

    /** Shared application window icon. */
    private final Image snakeLogo =
            ResourceLoader.loadImage(
                    GameResources.APPLICATION_ICON
            );

    // F14 - Load the shared theme resource once.

    /** External URL of the shared beige theme stylesheet. */
    private final String themeStylesheet =
            ResourceLoader.requireUrl(
                    GameResources.BEIGE_THEME_STYLESHEET
            ).toExternalForm();

    /**
     * Creates a view manager and installs shared
     * theme handling on the main-menu stage.
     */
    public ViewManager() {

        // F14 - Apply the shared theme to every menu scene.
        installTheme(primaryStage);
    }

    // =====================================================
    // Main menu initialisation
    // =====================================================

    /**
     * Loads, configures and displays the main-menu window.
     *
     * <p>Loads the main-menu layout using FXML and applies
     * its dedicated stylesheet. The shared colour theme is
     * applied through the installed scene listener.</p>
     *
     * <p>Configures the window title, icon and resizing
     * behaviour before displaying the stage.</p>
     *
     * @throws IllegalStateException if the main-menu FXML
     *         cannot be loaded due to an input/output failure
     */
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
     * <p>The theme changes colours only and does not
     * modify stage or scene dimensions.</p>
     *
     * <p>If a scene already exists, its root receives
     * the shared theme immediately.</p>
     *
     * @param stage the stage receiving shared theme handling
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
     *
     * @param root the scene root receiving the stylesheet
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

    /**
     * Returns the main-menu stage.
     *
     * @return the stage owned by this view manager
     */
    public Stage getPrimaryStage() {

        return primaryStage;
    }

    /**
     * Creates and configures a new gameplay stage.
     *
     * <p>Installs shared theme handling and configures
     * the window title, icon and resizing behaviour.</p>
     *
     * <p>This method does not assign a gameplay scene
     * or display the stage.</p>
     */
    public void initGameStage() {

        gameStage = new Stage();

        // F14 - Apply the same theme to gameplay.
        installTheme(gameStage);

        gameStage.setTitle("Snake Game");

        gameStage.getIcons().add(snakeLogo);

        gameStage.setResizable(false);
    }

    /**
     * Returns the most recently initialised gameplay stage.
     *
     * @return the gameplay stage, or null before initialisation
     */
    public Stage getGameStage() {

        return gameStage;
    }
}