package com.comp2042.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PauseResourceTest {

    @Test
    void shouldLocatePauseOverlayStylesheet() {

        assertTrue(
                GameResources.PAUSE_STYLESHEET
                        .startsWith("/")
        );

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.PAUSE_STYLESHEET
                )
        );
    }
}