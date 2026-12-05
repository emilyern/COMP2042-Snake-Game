
package com.comp2042.view;

import com.comp2042.controller.MainMenuController;

import org.junit.jupiter.api.Test;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.net.URL;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MenuResourceTest {

    private static final String MENU_RESOURCE =
            "/resources/views/MainMenu.fxml";

    private static final String CONTROLLER_NAME =
            "com.comp2042.controller.MainMenuController";

    private static final String APPLICATION_ICON =
            "@res/SnakeLogoWhite.png";

    // =====================================================
    // Resource loading helpers
    // =====================================================

    private URL getMenuResource() {

        URL resource =
                getClass().getResource(
                        MENU_RESOURCE
                );

        assertNotNull(
                resource,
                "MainMenu.fxml must exist"
        );

        return resource;
    }

    private Document loadMenuDocument()
            throws Exception {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(false);

        try (InputStream input =
                     getMenuResource().openStream()) {

            return factory.newDocumentBuilder()
                    .parse(input);
        }
    }

    // =====================================================
    // Application icon
    // =====================================================

    // Test 1

    @Test
    void shouldUseExistingApplicationIcon()
            throws Exception {

        Document document =
                loadMenuDocument();

        NodeList images =
                document.getElementsByTagName(
                        "Image"
                );

        boolean applicationIconFound = false;

        for (int index = 0;
             index < images.getLength();
             index++) {

            Element image =
                    (Element) images.item(index);

            String imagePath =
                    image.getAttribute("url");

            if (APPLICATION_ICON.equals(imagePath)) {

                applicationIconFound = true;

                URL resource = new URL(
                        getMenuResource(),
                        imagePath.substring(1)
                );

                try (InputStream input =
                             resource.openStream()) {

                    assertTrue(
                            input.read() != -1,
                            "Application icon must not be empty"
                    );
                }
            }
        }

        assertTrue(
                applicationIconFound,
                "Main menu must display the existing application icon"
        );
    }

    // =====================================================
    // F09 - Main menu action validation
    // =====================================================

    // Test 2

    @Test
    void shouldDefineFiveCorrectMenuActions()
            throws Exception {

        Document document =
                loadMenuDocument();

        Element root =
                document.getDocumentElement();

        assertEquals(
                CONTROLLER_NAME,
                root.getAttribute("fx:controller")
        );

        NodeList buttons =
                document.getElementsByTagName(
                        "Button"
                );

        Set<String> actions =
                new HashSet<>();

        int actionCount = 0;

        for (int index = 0;
             index < buttons.getLength();
             index++) {

            Element button =
                    (Element) buttons.item(index);

            String action =
                    button.getAttribute("onAction");

            if (!action.isBlank()) {

                actionCount++;

                assertTrue(
                        actions.add(action),
                        "Duplicate menu action: "
                                + action
                );
            }
        }

        assertEquals(
                Set.of(
                        "#handleStart",
                        "#handleContinueGame",
                        "#handleHowToPlay",
                        "#handleLeaderboard",
                        "#handleSettings"
                ),
                actions
        );

        assertEquals(
                5,
                actionCount
        );

        // Verify every FXML handler exists
        // in the actual controller.

        for (String action : actions) {

            String methodName =
                    action.substring(1);

            assertEquals(
                    void.class,
                    MainMenuController.class
                            .getMethod(methodName)
                            .getReturnType()
            );
        }
    }
}
