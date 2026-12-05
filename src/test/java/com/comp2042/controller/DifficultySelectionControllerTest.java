package com.comp2042.controller;

import com.comp2042.model.Difficulty;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class DifficultySelectionControllerTest {

    private List<Difficulty> selectedDifficulties;

    private AtomicInteger backCount;

    private DifficultySelectionController controller;

    @BeforeEach
    void setUp() {

        selectedDifficulties =
                new ArrayList<>();

        backCount =
                new AtomicInteger();

        controller =
                new DifficultySelectionController();

        controller.configure(
                selectedDifficulties::add,
                backCount::incrementAndGet
        );
    }

    // Test 1
    @Test
    void shouldDelegateEasySelection() {

        controller.handleEasy();

        assertEquals(
                List.of(Difficulty.EASY),
                selectedDifficulties
        );

        assertEquals(0, backCount.get());
    }

    // Test 2
    @Test
    void shouldDelegateNormalSelection() {

        controller.handleNormal();

        assertEquals(
                List.of(Difficulty.NORMAL),
                selectedDifficulties
        );

        assertEquals(0, backCount.get());
    }

    // Test 3
    @Test
    void shouldDelegateHardSelection() {

        controller.handleHard();

        assertEquals(
                List.of(Difficulty.HARD),
                selectedDifficulties
        );

        assertEquals(0, backCount.get());
    }

    // Test 4
    @Test
    void shouldDelegateBackNavigation() {

        controller.handleBack();

        assertEquals(1, backCount.get());

        assertTrue(
                selectedDifficulties.isEmpty()
        );
    }

    // Test 5
    @Test
    void shouldSupportRepeatedIndependentSelections() {

        controller.handleEasy();

        controller.handleNormal();

        controller.handleHard();

        controller.handleEasy();

        controller.handleBack();

        assertEquals(
                List.of(
                        Difficulty.EASY,
                        Difficulty.NORMAL,
                        Difficulty.HARD,
                        Difficulty.EASY
                ),
                selectedDifficulties
        );

        assertEquals(1, backCount.get());
    }

    // Test 6
    @Test
    void shouldRejectNullCallbacks() {

        assertThrows(
                NullPointerException.class,
                () -> controller.configure(
                        null,
                        () -> {}
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> controller.configure(
                        difficulty -> {},
                        null
                )
        );

        // Failed configuration must preserve the original callbacks.
        controller.handleEasy();

        controller.handleBack();

        assertEquals(
                List.of(Difficulty.EASY),
                selectedDifficulties
        );

        assertEquals(1, backCount.get());
    }

    // Test 7
    @Test
    void shouldRejectUnconfiguredActions() {

        DifficultySelectionController unconfigured =
                new DifficultySelectionController();

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleEasy
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleNormal
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleHard
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleBack
        );
    }

    // Test 8
    @Test
    void shouldPreserveOriginalCallbackException() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to start Endless Mode"
                );

        controller.configure(

                difficulty -> {
                    throw expected;
                },

                () -> {
                    throw expected;
                }
        );

        IllegalStateException selectionException =
                assertThrows(
                        IllegalStateException.class,
                        controller::handleHard
                );

        IllegalStateException backException =
                assertThrows(
                        IllegalStateException.class,
                        controller::handleBack
                );

        assertSame(
                expected,
                selectionException
        );

        assertSame(
                expected,
                backException
        );
    }
}