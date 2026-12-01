
package com.comp2042.controller;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

    @Test
    void shouldUpdateDisplayWhenGameIsWon() {

        AtomicBoolean displayUpdated = new AtomicBoolean(false);

        GameController.finishMovementTick(
                true,
                () -> {},
                () -> true,
                () -> {},
                () -> displayUpdated.set(true)
        );

        assertTrue(displayUpdated.get(),
                "Winning message and final score must be updated");
    }

    @Test
    void shouldDrawFinalBoardWhenGameIsWon() {

        AtomicBoolean boardDrawn = new AtomicBoolean(false);

        GameController.finishMovementTick(
                true,
                () -> {},
                () -> false,
                () -> boardDrawn.set(true),
                () -> {}
        );

        assertTrue(boardDrawn.get(),
                "The final game board must be drawn after winning");
    }

    @Test
    void shouldCompleteNormalMovementTick() {

        List<String> actions = new ArrayList<>();

        GameController.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> true,
                () -> actions.add("drawBoard"),
                () -> actions.add("updateDisplay")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "drawBoard",
                        "updateDisplay"
                ),
                actions
        );
    }

    @Test
    void shouldUpdateDisplayWhenBoardDrawingIsSkipped() {

        List<String> actions = new ArrayList<>();

        GameController.finishMovementTick(
                false,
                () -> actions.add("clearInput"),
                () -> false,
                () -> actions.add("drawBoard"),
                () -> actions.add("updateDisplay")
        );

        assertEquals(
                List.of(
                        "clearInput",
                        "updateDisplay"
                ),
                actions
        );
    }
}
