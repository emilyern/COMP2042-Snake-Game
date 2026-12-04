package com.comp2042.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudStylesheetTest {

    @Test
    void shouldLocateHudStylesheet() {

        assertNotNull(
                ResourceLoader.requireUrl(
                        GameResources.HUD_STYLESHEET
                )
        );
    }
}