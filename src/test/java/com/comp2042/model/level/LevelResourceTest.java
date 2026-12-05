
package com.comp2042.model.level;

import javafx.event.Event;
import javafx.fxml.FXML;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.NamedNodeMap;

import javax.xml.parsers.DocumentBuilderFactory;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class LevelResourceTest {

    private static final Path RESOURCE_DIRECTORY =
            Path.of("src", "main", "resources");

    private static final String FXML_NAMESPACE =
            "http://javafx.com/fxml/1";

    private static Path levelSelectionFile;

    private static Document levelSelectionDocument;

    private static Class<?> controllerClass;

    // =====================================================
    // Resource setup
    // =====================================================

    @BeforeAll
    static void setUp() throws Exception {

        levelSelectionFile =
                findLevelSelectionResource();

        levelSelectionDocument =
                readDocument(levelSelectionFile);

        String controllerName =
                levelSelectionDocument
                        .getDocumentElement()
                        .getAttributeNS(
                                FXML_NAMESPACE,
                                "controller"
                        );

        assertFalse(
                controllerName.isBlank(),
                "Level selection FXML must declare a controller."
        );

        controllerClass =
                Class.forName(
                        controllerName,
                        false,
                        LevelResourceTest.class.getClassLoader()
                );
    }

    private static Path findLevelSelectionResource()
            throws Exception {

        List<Path> matchingFiles =
                new ArrayList<>();

        try (Stream<Path> paths =
                     Files.walk(RESOURCE_DIRECTORY)) {

            List<Path> fxmlFiles =
                    paths.filter(Files::isRegularFile)
                            .filter(path ->
                                    path.toString().endsWith(".fxml"))
                            .toList();

            for (Path file : fxmlFiles) {

                Document document =
                        readDocument(file);

                String controller =
                        document.getDocumentElement()
                                .getAttributeNS(
                                        FXML_NAMESPACE,
                                        "controller"
                                );

                if (controller.endsWith(
                        ".LevelSelectionController")) {

                    matchingFiles.add(file);
                }
            }
        }

        assertEquals(
                1,
                matchingFiles.size(),
                "Exactly one level selection FXML is required."
        );

        return matchingFiles.getFirst();
    }

    private static Document readDocument(Path path)
            throws Exception {

        DocumentBuilderFactory factory =
                DocumentBuilderFactory.newInstance();

        factory.setNamespaceAware(true);

        factory.setFeature(
                "http://apache.org/xml/features/disallow-doctype-decl",
                true
        );

        try (InputStream input =
                     Files.newInputStream(path)) {

            return factory
                    .newDocumentBuilder()
                    .parse(input);
        }
    }

    private static String resourcePath(Path path) {

        return RESOURCE_DIRECTORY
                .relativize(path)
                .toString()
                .replace('\\', '/');
    }

    private static Set<String> findFXMLIds() {

        Set<String> ids =
                new HashSet<>();

        NodeList elements =
                levelSelectionDocument
                        .getElementsByTagName("*");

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

                ids.add(id);
            }
        }

        return ids;
    }

    private static boolean hasFXMLHandler(
            String methodName) {

        Class<?> currentClass =
                controllerClass;

        while (currentClass != null) {

            for (Method method :
                    currentClass.getDeclaredMethods()) {

                if (!method.getName().equals(methodName)) {

                    continue;
                }

                if (Modifier.isStatic(
                        method.getModifiers())) {

                    continue;
                }

                boolean accessible =
                        Modifier.isPublic(
                                method.getModifiers()
                        )
                                || method.isAnnotationPresent(
                                FXML.class
                        );

                boolean validParameters =
                        method.getParameterCount() == 0
                                || (
                                method.getParameterCount() == 1
                                        && Event.class.isAssignableFrom(
                                        method.getParameterTypes()[0]
                                )
                        );

                if (accessible && validParameters) {

                    return true;
                }
            }

            currentClass =
                    currentClass.getSuperclass();
        }

        return false;
    }

    // =====================================================
    // Test 1 - Level selection FXML exists
    // =====================================================

    @Test
    void levelSelectionFXMLShouldExist() {

        assertNotNull(levelSelectionFile);

        assertTrue(
                Files.isRegularFile(levelSelectionFile)
        );

        assertTrue(
                levelSelectionFile
                        .toString()
                        .endsWith(".fxml")
        );
    }

    // =====================================================
    // Test 2 - FXML is available at runtime
    // =====================================================

    @Test
    void levelSelectionFXMLShouldBeAvailableOnClasspath() {

        String path =
                resourcePath(levelSelectionFile);

        URL resource =
                LevelResourceTest.class
                        .getClassLoader()
                        .getResource(path);

        assertNotNull(
                resource,
                "Missing runtime FXML resource: " + path
        );
    }

    // =====================================================
    // Test 3 - Correct controller binding
    // =====================================================

    @Test
    void levelSelectionFXMLShouldUseCorrectController() {

        assertNotNull(controllerClass);

        assertEquals(
                "LevelSelectionController",
                controllerClass.getSimpleName()
        );

        assertFalse(
                controllerClass.isInterface()
        );

        assertFalse(
                Modifier.isAbstract(
                        controllerClass.getModifiers()
                )
        );
    }

    // =====================================================
    // Test 4 - Unique FXML identifiers
    // =====================================================

    @Test
    void levelSelectionFXMLShouldHaveUniqueIdentifiers() {

        Set<String> identifiers =
                new HashSet<>();

        NodeList elements =
                levelSelectionDocument
                        .getElementsByTagName("*");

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

                assertTrue(
                        identifiers.add(id),
                        "Duplicate fx:id: " + id
                );
            }
        }

        assertFalse(
                identifiers.isEmpty(),
                "Level selection should contain FXML bindings."
        );
    }

    // =====================================================
    // Test 5 - Controller field injection bindings
    // =====================================================

    @Test
    void controllerFXMLFieldsShouldMatchFXMLIdentifiers() {

        Set<String> identifiers =
                findFXMLIds();

        Class<?> currentClass =
                controllerClass;

        while (currentClass != null) {

            for (Field field :
                    currentClass.getDeclaredFields()) {

                if (field.isAnnotationPresent(FXML.class)
                        && !Modifier.isStatic(
                        field.getModifiers())) {

                    assertTrue(
                            identifiers.contains(
                                    field.getName()
                            ),
                            "Missing fx:id for controller field: "
                                    + field.getName()
                    );
                }
            }

            currentClass =
                    currentClass.getSuperclass();
        }
    }

    // =====================================================
    // Test 6 - Event handler bindings
    // =====================================================

    @Test
    void levelSelectionEventHandlersShouldExistInController() {

        NodeList elements =
                levelSelectionDocument
                        .getElementsByTagName("*");

        for (int index = 0;
             index < elements.getLength();
             index++) {

            Element element =
                    (Element) elements.item(index);

            NamedNodeMap attributes =
                    element.getAttributes();

            for (int attributeIndex = 0;
                 attributeIndex < attributes.getLength();
                 attributeIndex++) {

                Node attribute =
                        attributes.item(attributeIndex);

                String name =
                        attribute.getNodeName();

                String value =
                        attribute.getNodeValue();

                if (name.startsWith("on")
                        && value.startsWith("#")) {

                    String handlerName =
                            value.substring(1);

                    assertFalse(
                            handlerName.isBlank()
                    );

                    assertTrue(
                            hasFXMLHandler(handlerName),
                            "Missing FXML event handler: "
                                    + handlerName
                    );
                }
            }
        }
    }

    // =====================================================
    // Test 7 - Linked resource availability
    // =====================================================

    @Test
    void levelSelectionLinkedResourcesShouldExist() {

        NodeList elements =
                levelSelectionDocument
                        .getElementsByTagName("*");

        for (int index = 0;
             index < elements.getLength();
             index++) {

            Element element =
                    (Element) elements.item(index);

            NamedNodeMap attributes =
                    element.getAttributes();

            for (int attributeIndex = 0;
                 attributeIndex < attributes.getLength();
                 attributeIndex++) {

                Node attribute =
                        attributes.item(attributeIndex);

                String value =
                        attribute.getNodeValue();

                if (value.startsWith("@")) {

                    String[] references =
                            value.split(",");

                    for (String reference : references) {

                        reference =
                                reference.trim();

                        if (!reference.startsWith("@")) {

                            continue;
                        }

                        String location =
                                reference.substring(1);

                        assertFalse(
                                location.isBlank()
                        );

                        Path resolvedPath;

                        if (location.startsWith("/")) {

                            resolvedPath =
                                    RESOURCE_DIRECTORY.resolve(
                                            location.substring(1)
                                    );

                        } else {

                            resolvedPath =
                                    levelSelectionFile
                                            .getParent()
                                            .resolve(location);
                        }

                        resolvedPath =
                                resolvedPath.normalize();

                        assertTrue(
                                Files.isRegularFile(resolvedPath),
                                "Missing linked resource: "
                                        + location
                        );

                        URL runtimeResource =
                                LevelResourceTest.class
                                        .getClassLoader()
                                        .getResource(
                                                resourcePath(
                                                        resolvedPath
                                                )
                                        );

                        assertNotNull(
                                runtimeResource,
                                "Missing runtime resource: "
                                        + location
                        );
                    }
                }
            }
        }
    }
}
