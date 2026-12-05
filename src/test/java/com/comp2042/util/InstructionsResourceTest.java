package com.comp2042.util;

import com.comp2042.model.powerup.CoinType;

import org.junit.jupiter.api.Test;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.net.URL;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InstructionsResourceTest {

    private static final String FXML_NAMESPACE =
            "http://javafx.com/fxml/1";

    // Test 1
    @Test
    void shouldLocateInstructionsResources() {

        assertTrue(
                GameResources.INSTRUCTIONS_FXML
                        .startsWith("/")
        );

        assertTrue(
                GameResources.INSTRUCTIONS_STYLESHEET
                        .startsWith("/")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.INSTRUCTIONS_FXML
                )
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.INSTRUCTIONS_STYLESHEET
                )
        );
    }

    // Test 2
    @Test
    void shouldDefineCorrectInstructionsController()
            throws Exception {

        Document document =
                loadInstructionsDocument();

        Element root =
                document.getDocumentElement();

        assertEquals(
                "VBox",
                root.getLocalName()
        );

        assertEquals(
                "com.comp2042.controller.InstructionsController",
                root.getAttributeNS(
                        FXML_NAMESPACE,
                        "controller"
                )
        );
    }

    // Test 3
    @Test
    void shouldDefineAllInstructionActions()
            throws Exception {

        Document document =
                loadInstructionsDocument();

        NodeList buttons =
                document.getElementsByTagNameNS(
                        "*",
                        "Button"
                );

        assertEquals(
                5,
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
                        "Controls", "#handleControls",
                        "Game Modes", "#handleGameModes",
                        "Power-ups", "#handlePowerUps",
                        "Rules", "#handleRules",
                        "Back to Main Menu", "#handleBack"
                );

        assertEquals(
                expectedActions,
                actualActions
        );
    }

    // Test 4
    @Test
    void shouldDefineRequiredControllerFields()
            throws Exception {

        Document document =
                loadInstructionsDocument();

        NodeList elements =
                document.getElementsByTagName("*");

        Set<String> actualIds =
                new HashSet<>();

        for (int index = 0;
             index < elements.getLength();
             index++) {

            Element element =
                    (Element) elements.item(index);

            String id =
                    element.getAttributeNS(
                            FXML_NAMESPACE,
                            "id"
                    );

            if (!id.isBlank()) {

                actualIds.add(id);
            }
        }

        Set<String> expectedIds =
                Set.of(
                        "controlsButton",
                        "gameModesButton",
                        "powerUpsButton",
                        "rulesButton",
                        "instructionContent",
                        "instructionScrollPane"
                );

        assertEquals(
                expectedIds,
                actualIds
        );
    }

    // Test 5
    @Test
    void shouldLocateAllExistingCoinImages() {

        for (CoinType coinType
                : CoinType.values()) {

            assertNotNull(
                    ResourceLoader.requireUrl(
                            coinType.getImagePath()
                    )
            );
        }
    }

    private Document loadInstructionsDocument()
            throws Exception {

        URL resource =
                ResourceLoader.requireUrl(
                        GameResources.INSTRUCTIONS_FXML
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