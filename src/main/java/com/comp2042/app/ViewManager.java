
package com.comp2042.app;

import com.comp2042.util.ResourceLoader;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

public class ViewManager {

    private Stage primaryStage = new Stage();

    private AnchorPane root;

    private Stage gameStage;

    // B21 - Load the application logo through
    // the validated resource-loading utility.
    private Image snakeLogo = ResourceLoader.loadImage(
            "resources/views/res/SnakeLogoWhite.png"
    );

    public ViewManager() {

    }

    public void initalizeMainMenu() {

        try {

            // B21 - Resolve and validate the FXML resource.
            FXMLLoader loader = new FXMLLoader(
                    ResourceLoader.requireUrl(
                            "/resources/views/MainMenu.fxml"
                    )
            );

            root = loader.load();

        } catch (IOException exception) {

            // B21 - Stop initialisation when FXML loading fails.
            throw new IllegalStateException(
                    "Failed to load main menu FXML: "
                            + "/resources/views/MainMenu.fxml",
                    exception
            );
        }

        Scene mainScene = new Scene(root);

        primaryStage.setScene(mainScene);

        primaryStage.setResizable(false);

        primaryStage.getIcons().add(snakeLogo);

        primaryStage.setTitle("Snake Game");

        primaryStage.show();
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
