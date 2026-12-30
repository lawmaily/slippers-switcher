package io.slippersswitcher;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JavaToolchainTest {
    @Test
    void runsTestsOnJava21() {
        assertEquals(21, Runtime.version().feature());
    }
}
