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

class DifficultyResourceTest {

    private static final String FXML_NAMESPACE =
            "http://javafx.com/fxml/1";

    // Test 1
    @Test
    void shouldLocateDifficultySelectionResources() {

        assertTrue(
                GameResources.DIFFICULTY_SELECTION_FXML
                        .startsWith("/")
        );

        assertTrue(
                GameResources.DIFFICULTY_SELECTION_STYLESHEET
                        .startsWith("/")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.DIFFICULTY_SELECTION_FXML
                )
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.DIFFICULTY_SELECTION_STYLESHEET
                )
        );
    }

    // Test 2
    @Test
    void shouldDefineCorrectDifficultySelectionController()
            throws Exception {

        Document document =
                loadDifficultyDocument();

        Element root =
                document.getDocumentElement();

        assertEquals(
                "VBox",
                root.getLocalName()
        );

        assertEquals(
                "com.comp2042.controller.DifficultySelectionController",
                root.getAttributeNS(
                        FXML_NAMESPACE,
                        "controller"
                )
        );
    }

    // Test 3
    @Test
    void shouldDefineAllDifficultySelectionActions()
            throws Exception {

        Document document =
                loadDifficultyDocument();

        NodeList buttons =
                document.getElementsByTagNameNS(
                        "*",
                        "Button"
                );

        assertEquals(
                4,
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
                        "Easy", "#handleEasy",
                        "Normal", "#handleNormal",
                        "Hard", "#handleHard",
                        "Back to Game Modes", "#handleBack"
                );

        assertEquals(
                expectedActions,
                actualActions
        );
    }

    private Document loadDifficultyDocument()
            throws Exception {

        URL resource =
                ResourceLoader.requireUrl(
                        GameResources.DIFFICULTY_SELECTION_FXML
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