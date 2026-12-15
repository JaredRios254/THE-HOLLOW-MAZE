package com.hollowmaze.systems.noise;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NoiseConfigTest {

    @Test
    void shouldProvideAgreedDefaultValues() {
        NoiseConfig config = NoiseConfig.defaultConfig();
        assertEquals(100f, config.maximumNoise());
        assertEquals(2f, config.walkingNoisePerSecond());
        assertEquals(5f, config.runningNoisePerSecond());
        assertEquals(0.5f, config.crouchingNoisePerSecond());
        assertEquals(1.3f, config.decay100To80Seconds());
        assertEquals(1.2f, config.decay80To60Seconds());
        assertEquals(1.1f, config.decay60To40Seconds());
        assertEquals(0.8f, config.decay40To20Seconds());
        assertEquals(2.3f, config.decay20To0Seconds());
    }

    @Test
    void shouldRejectMaximumDifferentFromOneHundred() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoiseConfig(90f, 2f, 5f, 0.5f, 1.3f, 1.2f, 1.1f, 0.8f, 2.3f));
    }

    @Test
    void shouldRejectNegativeMovementRates() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoiseConfig(100f, -1f, 5f, 0.5f, 1.3f, 1.2f, 1.1f, 0.8f, 2.3f));
        assertThrows(IllegalArgumentException.class,
                () -> new NoiseConfig(100f, 2f, 5f, -0.5f, 1.3f, 1.2f, 1.1f, 0.8f, 2.3f));
    }

    @Test
    void shouldRejectInvalidDecayDurations() {
        assertThrows(IllegalArgumentException.class,
                () -> new NoiseConfig(100f, 2f, 5f, 0.5f, 0f, 1.2f, 1.1f, 0.8f, 2.3f));
    }
}
