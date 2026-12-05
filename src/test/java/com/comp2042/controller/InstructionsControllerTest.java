package com.comp2042.controller;

import com.comp2042.model.InstructionTopic;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class InstructionsControllerTest {

    private InstructionsController controller;

    private List<InstructionTopic> selectedTopics;

    private AtomicInteger backCount;

    @BeforeEach
    void setUp() {

        controller =
                new InstructionsController();

        selectedTopics =
                new ArrayList<>();

        backCount =
                new AtomicInteger();

        controller.configure(
                selectedTopics::add,
                backCount::incrementAndGet
        );
    }

    // Test 1
    @Test
    void shouldSelectControlsByDefault() {

        assertEquals(
                InstructionTopic.CONTROLS,
                controller.getSelectedTopic()
        );

        assertEquals(
                List.of(InstructionTopic.CONTROLS),
                selectedTopics
        );
    }

    // Test 2
    @Test
    void shouldSelectControlsTopic() {

        controller.handleGameModes();

        controller.handleControls();

        assertEquals(
                InstructionTopic.CONTROLS,
                controller.getSelectedTopic()
        );

        assertEquals(
                InstructionTopic.CONTROLS,
                selectedTopics.getLast()
        );
    }

    // Test 3
    @Test
    void shouldSelectGameModesTopic() {

        controller.handleGameModes();

        assertEquals(
                InstructionTopic.GAME_MODES,
                controller.getSelectedTopic()
        );

        assertEquals(
                InstructionTopic.GAME_MODES,
                selectedTopics.getLast()
        );
    }

    // Test 4
    @Test
    void shouldSelectPowerUpsTopic() {

        controller.handlePowerUps();

        assertEquals(
                InstructionTopic.POWER_UPS,
                controller.getSelectedTopic()
        );

        assertEquals(
                InstructionTopic.POWER_UPS,
                selectedTopics.getLast()
        );
    }

    // Test 5
    @Test
    void shouldSelectRulesTopic() {

        controller.handleRules();

        assertEquals(
                InstructionTopic.RULES,
                controller.getSelectedTopic()
        );

        assertEquals(
                InstructionTopic.RULES,
                selectedTopics.getLast()
        );
    }

    // Test 6
    @Test
    void shouldDelegateBackToMainMenu() {

        controller.handleBack();

        assertEquals(
                1,
                backCount.get()
        );

        assertEquals(
                InstructionTopic.CONTROLS,
                controller.getSelectedTopic()
        );
    }

    // Test 7
    @Test
    void shouldSupportRepeatedTopicSelection() {

        controller.handlePowerUps();

        controller.handleRules();

        controller.handleGameModes();

        controller.handleControls();

        controller.handlePowerUps();

        assertEquals(
                List.of(
                        InstructionTopic.CONTROLS,
                        InstructionTopic.POWER_UPS,
                        InstructionTopic.RULES,
                        InstructionTopic.GAME_MODES,
                        InstructionTopic.CONTROLS,
                        InstructionTopic.POWER_UPS
                ),
                selectedTopics
        );

        assertEquals(
                InstructionTopic.POWER_UPS,
                controller.getSelectedTopic()
        );
    }

    // Test 8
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
                        topic -> {},
                        null
                )
        );

        // Existing valid callbacks must remain available.

        controller.handleRules();

        controller.handleBack();

        assertEquals(
                InstructionTopic.RULES,
                selectedTopics.getLast()
        );

        assertEquals(
                1,
                backCount.get()
        );
    }

    // Test 9
    @Test
    void shouldRejectUnconfiguredActions() {

        InstructionsController unconfigured =
                new InstructionsController();

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleControls
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleGameModes
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handlePowerUps
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleRules
        );

        assertThrows(
                IllegalStateException.class,
                unconfigured::handleBack
        );
    }

    // Test 10
    @Test
    void shouldPreserveOriginalCallbackExceptions() {

        IllegalStateException expected =
                new IllegalStateException(
                        "Unable to display instruction topic"
                );

        controller.configure(

                topic -> {

                    if (topic == InstructionTopic.RULES) {

                        throw expected;
                    }
                },

                () -> {
                    throw expected;
                }
        );

        IllegalStateException topicException =
                assertThrows(
                        IllegalStateException.class,
                        controller::handleRules
                );

        IllegalStateException backException =
                assertThrows(
                        IllegalStateException.class,
                        controller::handleBack
                );

        assertSame(
                expected,
                topicException
        );

        assertSame(
                expected,
                backException
        );

        // Failed selection must not change the selected topic.

        assertEquals(
                InstructionTopic.CONTROLS,
                controller.getSelectedTopic()
        );
    }
}