package com.comp2042;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuildSmokeTest {

    @Test
    void shouldExecuteJUnitTestSuccessfully() {
        assertEquals(4, 2 + 2);
    }
}