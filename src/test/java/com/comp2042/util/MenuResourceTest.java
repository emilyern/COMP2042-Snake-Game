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

class MenuResourceTest {

    private static final String FXML_NAMESPACE =
            "http://javafx.com/fxml/1";

    // Test 1
    @Test
    void shouldLocateMainMenuStylesheet() {

        assertTrue(
                GameResources.MAIN_MENU_STYLESHEET
                        .startsWith("/")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.MAIN_MENU_STYLESHEET
                )
        );
    }

    // Test 2
    @Test
    void shouldUseExistingApplicationIcon()
            throws Exception {

        Document document =
                loadMenuDocument();

        NodeList images =
                document.getElementsByTagNameNS(
                        "*",
                        "Image"
                );

        assertEquals(
                1,
                images.getLength()
        );

        Element logo =
                (Element) images.item(0);

        assertEquals(
                "@res/SnakeLogoWhite.png",
                logo.getAttribute("url")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.APPLICATION_ICON
                )
        );
    }

    // Test 3
    @Test
    void shouldDefineThreeCorrectMenuActions()
            throws Exception {

        Document document =
                loadMenuDocument();

        Element root =
                document.getDocumentElement();

        assertEquals(
                "AnchorPane",
                root.getLocalName()
        );

        assertEquals(
                "com.comp2042.controller.MainMenuController",
                root.getAttributeNS(
                        FXML_NAMESPACE,
                        "controller"
                )
        );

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
                        "Play Game", "#handleStart",
                        "How to Play", "#handleHowToPlay",
                        "Settings", "#handleSettings"
                );

        assertEquals(
                expectedActions,
                actualActions
        );
    }

    private Document loadMenuDocument()
            throws Exception {

        URL fxmlResource =
                ResourceLoader.requireUrl(
                        GameResources.MAIN_MENU_FXML
                );

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        try (InputStream input =
                     fxmlResource.openStream()) {

            return factory
                    .newDocumentBuilder()
                    .parse(input);
        }
    }
}