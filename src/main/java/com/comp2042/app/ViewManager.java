package com.comp2042.app;

import com.comp2042.util.GameLogger;
import com.comp2042.util.GameResources;
import com.comp2042.util.ResourceLoader;

import javafx.fxml.FXMLLoader;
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

    public ViewManager() {
    }

    // R17 - Correct method naming and reduce mutable state.
    public void initialiseMainMenu() {

        AnchorPane menuRoot;

        try {

            FXMLLoader loader = new FXMLLoader(
                    ResourceLoader.requireUrl(
                            GameResources.MAIN_MENU_FXML
                    )
            );

            // R17 - Keep the scene root as a local variable.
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

        primaryStage.setScene(menuScene);

        primaryStage.setResizable(false);

        primaryStage.getIcons().add(snakeLogo);

        primaryStage.setTitle("Snake Game");

        primaryStage.show();

        GameLogger.info(
                LOGGER,
                "Main menu initialised successfully"
        );
    }

    public Stage getPrimaryStage() {

        return primaryStage;
    }

    public void initGameStage() {

        gameStage = new Stage();

        gameStage.setTitle("Snake Game");

        gameStage.getIcons().add(snakeLogo);

        gameStage.setResizable(false);
    }

    public Stage getGameStage() {

        return gameStage;
    }
}