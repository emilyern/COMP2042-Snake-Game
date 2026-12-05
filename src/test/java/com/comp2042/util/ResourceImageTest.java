
package com.comp2042.util;

import javafx.scene.image.Image;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceImageTest {

    private static final String IMAGE_DIRECTORY =
            "/resources/views/res/";

    private static final String INVALID_IMAGE =
            "/resources/views/styling.css";

    private static final String ADVENTURE_STYLESHEET =
            "/css/adventure-win.css";

    @BeforeAll
    static void setUp() throws Exception {

        FxTestSupport.startToolkit();
    }

    // =====================================================
    // Test 1 - Successful image loading
    // =====================================================

    @Test
    void shouldLoadAllRequiredGameImages()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            String[] imageFiles = {

                    "snakehead.png",
                    "snakebody.png",
                    "snaketurnleft.png",
                    "snaketail.png",

                    "redcoin.png",
                    "goldcoin.png",
                    "rainbowcoin.png",
                    "bluecoin.png",
                    "silvercoin.png",

                    "SnakeLogoWhite.png"
            };

            for (String file : imageFiles) {

                String path =
                        IMAGE_DIRECTORY + file;

                Image image =
                        ResourceLoader.loadImage(path);

                assertNotNull(
                        image,
                        "Image should not be null: " + path
                );

                assertFalse(
                        image.isError(),
                        "Image should load successfully: " + path
                );

                assertTrue(
                        image.getWidth() > 0,
                        "Image width must be positive: " + path
                );

                assertTrue(
                        image.getHeight() > 0,
                        "Image height must be positive: " + path
                );

                assertNotNull(
                        image.getPixelReader(),
                        "Image should contain readable pixels: "
                                + path
                );

                assertNull(
                        image.getException(),
                        "Valid image should not contain an exception."
                );
            }
        });
    }

    // =====================================================
    // Test 2 - Invalid image decoding
    // =====================================================

    @Test
    void shouldRejectNonImageResource()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            // The resource exists but is not a valid image.

            assertNotNull(
                    ResourceLoader.requireUrl(INVALID_IMAGE)
            );

            IllegalStateException exception =
                    assertThrows(
                            IllegalStateException.class,
                            () -> ResourceLoader.loadImage(
                                    INVALID_IMAGE
                            )
                    );

            assertTrue(
                    exception.getMessage().contains(
                            "Failed to load image resource"
                    )
            );

            assertTrue(
                    exception.getMessage().contains(
                            INVALID_IMAGE
                    )
            );

            assertNotNull(
                    exception.getCause(),
                    "The original decoding exception must be preserved."
            );
        });
    }

    // =====================================================
    // Test 3 - Adventure victory stylesheet
    // =====================================================

    @Test
    void shouldResolveAdventureVictoryStylesheet() {

        assertNotNull(
                ResourceLoader.requireUrl(
                        ADVENTURE_STYLESHEET
                )
        );

        assertEquals(
                ResourceLoader.requireUrl(
                        ADVENTURE_STYLESHEET
                ),
                ResourceLoader.requireUrl(
                        "css/adventure-win.css"
                )
        );
    }
}
