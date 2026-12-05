package com.comp2042.util;

import org.junit.jupiter.api.Test;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GameModeResourceTest {

    private static final String FXML_NAMESPACE =
            "http://javafx.com/fxml/1";

    // Test 1
    @Test
    void shouldLocateGameModeStylesheet() {

        assertTrue(
                GameResources.GAME_MODE_STYLESHEET
                        .startsWith("/")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.GAME_MODE_STYLESHEET
                )
        );
    }

    // Test 2
    @Test
    void shouldDefineCorrectGameModeController()
            throws Exception {

        Document document =
                loadModeDocument();

        Element root =
                document.getDocumentElement();

        assertEquals(
                "VBox",
                root.getLocalName()
        );

        assertEquals(
                "com.comp2042.controller.GameModeController",
                root.getAttributeNS(
                        FXML_NAMESPACE,
                        "controller"
                )
        );
    }

    // Test 3
    @Test
    void shouldDefineAllModeSelectionActions()
            throws Exception {

        Document document =
                loadModeDocument();

        NodeList buttons =
                document.getElementsByTagNameNS(
                        "*",
                        "Button"
                );

        assertEquals(
                3,
                buttons.getLength()
        );

        Map<String, String> actualActions =
                new HashMap<>();

        for (int index = 0;
             index < buttons.getLength();
             index++) {

            Element button =
                    (Element) buttons.item(index);

            actualActions.put(
                    button.getAttribute("text"),
                    button.getAttribute("onAction")
            );
        }

        Map<String, String> expectedActions =
                Map.of(
                        "Play Adventure",
                        "#handleAdventure",

                        "Play Endless",
                        "#handleEndless",

                        "Back to Main Menu",
                        "#handleBack"
                );

        assertEquals(
                expectedActions,
                actualActions
        );
    }

    private Document loadModeDocument()
            throws Exception {

        URL resource =
                ResourceLoader.requireUrl(
                        GameResources.GAME_MODE_FXML
                );

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        try (InputStream input =
                     resource.openStream()) {

            return factory
                    .newDocumentBuilder()
                    .parse(input);
        }
    }
}