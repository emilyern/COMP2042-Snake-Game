
package com.comp2042.view;

import com.comp2042.model.powerup.ActivePowerUp;
import com.comp2042.model.powerup.PowerUpManager;
import com.comp2042.model.powerup.PowerUpSnapshot;
import com.comp2042.model.powerup.PowerUpType;
import com.comp2042.util.FxTestSupport;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PowerUpHudTest {

    private static final double EPSILON = 0.000001;

    @BeforeAll
    static void initialiseJavaFX() throws Exception {

        FxTestSupport.startToolkit();
    }

    private HBox cards(PowerUpHud hud) {

        return (HBox) hud.getContainer().lookup(
                "#power-up-cards"
        );
    }

    private Label emptyLabel(PowerUpHud hud) {

        return (Label) hud.getContainer().lookup(
                "#power-up-empty"
        );
    }

    private Node card(
            PowerUpHud hud,
            String identifier) {

        return hud.getContainer().lookup(
                "#power-up-" + identifier
        );
    }

    private Label countdown(
            PowerUpHud hud,
            String identifier) {

        return (Label) hud.getContainer().lookup(
                "#power-up-" + identifier + "-time"
        );
    }

    private ProgressBar progress(
            PowerUpHud hud,
            String identifier) {

        return (ProgressBar) hud.getContainer().lookup(
                "#power-up-" + identifier + "-progress"
        );
    }

    // Test 1

    @Test
    void initialHudShouldDisplayEmptyState()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            assertEquals(
                    "No active power-ups",
                    emptyLabel(hud).getText()
            );

            assertTrue(emptyLabel(hud).isVisible());

            assertTrue(emptyLabel(hud).isManaged());

            assertFalse(cards(hud).isVisible());

            assertTrue(
                    cards(hud).getChildren().isEmpty()
            );
        });
    }

    // Test 2

    @Test
    void shieldShouldDisplayFullDuration()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.SHIELD);

            hud.update(manager.snapshot());

            assertNotNull(card(hud, "shield"));

            assertEquals(
                    "10.0s",
                    countdown(hud, "shield").getText()
            );

            assertEquals(
                    1.0,
                    progress(hud, "shield").getProgress(),
                    EPSILON
            );

            assertFalse(emptyLabel(hud).isVisible());

            assertFalse(emptyLabel(hud).isManaged());

            assertTrue(cards(hud).isVisible());
        });
    }

    // Test 3

    @Test
    void countdownShouldReflectRemainingDuration()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.SHIELD);

            manager.advance(
                    Duration.ofMillis(2500)
            );

            hud.update(manager.snapshot());

            assertEquals(
                    "7.5s",
                    countdown(hud, "shield").getText()
            );

            assertEquals(
                    0.75,
                    progress(hud, "shield").getProgress(),
                    EPSILON
            );
        });
    }

    // Test 4

    @Test
    void shouldDisplayThreeCompatibleEffects()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.SHIELD);
            manager.activate(PowerUpType.GHOST);
            manager.activate(PowerUpType.SLOW_MOTION);

            hud.update(manager.snapshot());

            assertEquals(
                    3,
                    cards(hud).getChildren().size()
            );

            assertNotNull(card(hud, "shield"));

            assertNotNull(card(hud, "ghost"));

            assertNotNull(card(hud, "slow-motion"));

            assertNull(card(hud, "rainbow"));
        });
    }

    // Test 5

    @Test
    void replacingSpeedEffectShouldReplaceCard()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.RAINBOW);

            hud.update(manager.snapshot());

            assertNotNull(card(hud, "rainbow"));

            manager.activate(PowerUpType.SLOW_MOTION);

            hud.update(manager.snapshot());

            assertNull(card(hud, "rainbow"));

            assertNotNull(card(hud, "slow-motion"));

            assertEquals(
                    "8.0s",
                    countdown(hud, "slow-motion").getText()
            );

            assertEquals(
                    1,
                    cards(hud).getChildren().size()
            );
        });
    }

    // Test 6

    @Test
    void refreshingEffectShouldRestoreFullProgress()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.RAINBOW);

            manager.advance(Duration.ofSeconds(4));

            hud.update(manager.snapshot());

            assertEquals(
                    "2.0s",
                    countdown(hud, "rainbow").getText()
            );

            Node originalCard =
                    card(hud, "rainbow");

            manager.activate(PowerUpType.RAINBOW);

            hud.update(manager.snapshot());

            assertEquals(
                    "6.0s",
                    countdown(hud, "rainbow").getText()
            );

            assertEquals(
                    1.0,
                    progress(hud, "rainbow").getProgress(),
                    EPSILON
            );

            assertSame(
                    originalCard,
                    card(hud, "rainbow")
            );
        });
    }

    // Test 7

    @Test
    void expiredEffectShouldBeRemoved()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.RAINBOW);
            manager.activate(PowerUpType.SHIELD);

            hud.update(manager.snapshot());

            manager.advance(Duration.ofSeconds(6));

            hud.update(manager.snapshot());

            assertNull(card(hud, "rainbow"));

            assertNotNull(card(hud, "shield"));

            assertEquals(
                    "4.0s",
                    countdown(hud, "shield").getText()
            );

            assertEquals(
                    1,
                    cards(hud).getChildren().size()
            );
        });
    }

    // Test 8

    @Test
    void consumedShieldShouldBeRemoved()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.SHIELD);
            manager.activate(PowerUpType.GHOST);

            hud.update(manager.snapshot());

            assertTrue(manager.consumeShield());

            hud.update(manager.snapshot());

            assertNull(card(hud, "shield"));

            assertNotNull(card(hud, "ghost"));

            assertEquals(
                    1,
                    cards(hud).getChildren().size()
            );
        });
    }

    // Test 9

    @Test
    void clearShouldRestoreEmptyState()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.RAINBOW);
            manager.activate(PowerUpType.GHOST);
            manager.activate(PowerUpType.SHIELD);

            hud.update(manager.snapshot());

            hud.clear();

            assertTrue(
                    cards(hud).getChildren().isEmpty()
            );

            assertTrue(emptyLabel(hud).isVisible());

            assertTrue(emptyLabel(hud).isManaged());

            assertFalse(cards(hud).isVisible());

            assertEquals(
                    3,
                    manager.snapshot().effects().size()
            );
        });
    }

    // Test 10

    @Test
    void identicalSnapshotsShouldPreserveExistingCards()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            manager.activate(PowerUpType.SHIELD);

            PowerUpSnapshot snapshot =
                    manager.snapshot();

            hud.update(snapshot);

            Node originalCard =
                    card(hud, "shield");

            hud.update(snapshot);

            hud.update(manager.snapshot());

            assertSame(
                    originalCard,
                    card(hud, "shield")
            );

            assertEquals(
                    "10.0s",
                    countdown(hud, "shield").getText()
            );
        });
    }

    // Test 11

    @Test
    void nearlyExpiredEffectShouldDisplayPositiveTime()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            ActivePowerUp effect =
                    new ActivePowerUp(
                            PowerUpType.SHIELD,
                            Duration.ofMillis(10)
                    );

            hud.update(
                    new PowerUpSnapshot(
                            List.of(effect)
                    )
            );

            assertEquals(
                    "0.1s",
                    countdown(hud, "shield").getText()
            );

            assertEquals(
                    0.001,
                    progress(hud, "shield").getProgress(),
                    EPSILON
            );
        });
    }

    // Test 12

    @Test
    void hudShouldMaintainConsistentHeight()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            PowerUpManager manager =
                    new PowerUpManager();

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer().getMinHeight(),
                    EPSILON
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer().getPrefHeight(),
                    EPSILON
            );

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer().getMaxHeight(),
                    EPSILON
            );

            manager.activate(PowerUpType.SHIELD);
            manager.activate(PowerUpType.GHOST);
            manager.activate(PowerUpType.SLOW_MOTION);

            hud.update(manager.snapshot());

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer().getPrefHeight(),
                    EPSILON
            );

            hud.clear();

            assertEquals(
                    PowerUpHud.HEIGHT,
                    hud.getContainer().getPrefHeight(),
                    EPSILON
            );
        });
    }

    // Test 13

    @Test
    void hudShouldLoadStylesheetAndIgnoreMouseInput()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            assertTrue(
                    hud.getContainer()
                            .getStylesheets()
                            .stream()
                            .anyMatch(url ->
                                    url.endsWith(
                                            "/css/power-up-hud.css"
                                    ))
            );

            assertTrue(
                    hud.getContainer().isMouseTransparent()
            );
        });
    }

    // Test 14

    @Test
    void shouldRejectNullSnapshot()
            throws Exception {

        FxTestSupport.runAndWait(() -> {

            PowerUpHud hud = new PowerUpHud();

            assertThrows(
                    NullPointerException.class,
                    () -> hud.update(null)
            );
        });
    }
}
