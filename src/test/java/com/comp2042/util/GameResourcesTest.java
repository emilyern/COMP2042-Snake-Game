package com.comp2042.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameResourcesTest {

    @Test
    void shouldLocateMainMenuFxml() {

        assertResourceExists(
                GameResources.MAIN_MENU_FXML
        );
    }

    @Test
    void shouldLocateStylesheet() {

        assertResourceExists(
                GameResources.STYLESHEET
        );
    }

    @Test
    void shouldLocateApplicationIcon() {

        assertResourceExists(
                GameResources.APPLICATION_ICON
        );
    }

    @Test
    void shouldLocateSnakeHead() {

        assertResourceExists(
                GameResources.SNAKE_HEAD
        );
    }

    @Test
    void shouldLocateSnakeBody() {

        assertResourceExists(
                GameResources.SNAKE_BODY
        );
    }

    @Test
    void shouldLocateSnakeTurn() {

        assertResourceExists(
                GameResources.SNAKE_TURN
        );
    }

    @Test
    void shouldLocateSnakeTail() {

        assertResourceExists(
                GameResources.SNAKE_TAIL
        );
    }

    @Test
    void shouldLocateNormalCoin() {

        assertResourceExists(
                GameResources.NORMAL_COIN
        );
    }

    @Test
    void shouldLocateGoldCoin() {

        assertResourceExists(
                GameResources.GOLD_COIN
        );
    }

    @Test
    void shouldLocateRainbowCoin() {

        assertResourceExists(
                GameResources.RAINBOW_COIN
        );
    }

    @Test
    void shouldLocateBlueCoin() {

        assertResourceExists(
                GameResources.BLUE_COIN
        );
    }

    @Test
    void shouldLocateSilverCoin() {

        assertResourceExists(
                GameResources.SILVER_COIN
        );
    }

    private void assertResourceExists(String path) {

        assertTrue(
                path.startsWith("/"),
                "Resource must use an absolute classpath location"
        );

        assertNotNull(
                ResourceLoader.requireUrl(path),
                "Missing resource: " + path
        );
    }
}