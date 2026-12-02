
package com.comp2042.util;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;

class ResourceLoaderTest {

    private static final String IMAGE_DIRECTORY =
            "/resources/views/res/";

    private static final String VALID_RESOURCE =
            IMAGE_DIRECTORY + "snakehead.png";

    private static final String MISSING_RESOURCE =
            IMAGE_DIRECTORY + "missing_b21_resource.png";

    // B21 - Valid classpath resource lookup

    @Test
    void shouldResolveAbsoluteResourcePath() {

        URL resource = ResourceLoader.requireUrl(
                VALID_RESOURCE
        );

        assertNotNull(resource);
    }

    @Test
    void shouldResolvePathWithoutLeadingSlash() {

        URL resource = ResourceLoader.requireUrl(
                "resources/views/res/snakehead.png"
        );

        assertNotNull(resource);
    }

    @Test
    void shouldResolveEquivalentResourcePaths() {

        URL absoluteResource =
                ResourceLoader.requireUrl(
                        VALID_RESOURCE
                );

        URL relativeResource =
                ResourceLoader.requireUrl(
                        "resources/views/res/snakehead.png"
                );

        assertNotNull(absoluteResource);

        assertNotNull(relativeResource);

        assertEquals(
                absoluteResource.toExternalForm(),
                relativeResource.toExternalForm()
        );
    }

    // B21 - Missing-resource handling

    @Test
    void shouldRejectMissingAbsoluteResource() {

        assertThrows(
                IllegalStateException.class,
                () -> ResourceLoader.requireUrl(
                        MISSING_RESOURCE
                )
        );
    }

    @Test
    void shouldRejectMissingRelativeResource() {

        assertThrows(
                IllegalStateException.class,
                () -> ResourceLoader.requireUrl(
                        "resources/views/res/"
                                + "missing_b21_resource.png"
                )
        );
    }

    @Test
    void shouldIncludeResourcePathInExceptionMessage() {

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> ResourceLoader.requireUrl(
                                MISSING_RESOURCE
                        )
                );

        assertNotNull(exception.getMessage());

        assertTrue(
                exception.getMessage().contains(
                        MISSING_RESOURCE
                )
        );
    }

    // B21 - Invalid path validation

    @Test
    void shouldRejectNullResourcePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ResourceLoader.requireUrl(null)
        );
    }

    @Test
    void shouldRejectEmptyResourcePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ResourceLoader.requireUrl("")
        );
    }

    @Test
    void shouldRejectBlankResourcePath() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ResourceLoader.requireUrl("   ")
        );
    }

    @Test
    void shouldRejectClasspathRootAsResource() {

        assertThrows(
                IllegalArgumentException.class,
                () -> ResourceLoader.requireUrl("/")
        );
    }

    // B21 - Existing snake resources

    @Test
    void shouldResolveAllSnakeSpriteResources() {

        String[] spriteFiles = {
                "snakehead.png",
                "snakebody.png",
                "snaketurnleft.png",
                "snaketail.png"
        };

        for (String file : spriteFiles) {

            String path = IMAGE_DIRECTORY + file;

            assertNotNull(
                    ResourceLoader.requireUrl(path),
                    "Missing snake sprite: " + path
            );
        }
    }

    // B21 - Existing coin resources

    @Test
    void shouldResolveAllCoinImageResources() {

        String[] coinFiles = {
                "redcoin.png",
                "bluecoin.png",
                "goldcoin.png",
                "rainbowcoin.png",
                "silvercoin.png"
        };

        for (String file : coinFiles) {

            String path = IMAGE_DIRECTORY + file;

            assertNotNull(
                    ResourceLoader.requireUrl(path),
                    "Missing coin image: " + path
            );
        }
    }

    // B21 - Application logo

    @Test
    void shouldResolveApplicationLogo() {

        URL logo = ResourceLoader.requireUrl(
                IMAGE_DIRECTORY + "SnakeLogoWhite.png"
        );

        assertNotNull(logo);
    }

    // B21 - CSS resource

    @Test
    void shouldResolveCssResource() {

        URL stylesheet = ResourceLoader.requireUrl(
                "/resources/views/styling.css"
        );

        assertNotNull(stylesheet);
    }

    // B21 - FXML resource

    @Test
    void shouldResolveMainMenuFxmlResource() {

        URL fxml = ResourceLoader.requireUrl(
                "/resources/views/MainMenu.fxml"
        );

        assertNotNull(fxml);
    }

    // B21 - Resource accessibility

    @Test
    void shouldAllowReadingResolvedResource()
            throws IOException {

        URL resource = ResourceLoader.requireUrl(
                VALID_RESOURCE
        );

        assertNotNull(resource);

        try (InputStream inputStream =
                     resource.openStream()) {

            assertTrue(
                    inputStream.read() != -1,
                    "Resource must not be empty"
            );
        }
    }
}
