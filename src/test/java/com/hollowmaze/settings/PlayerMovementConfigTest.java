package com.hollowmaze.settings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerMovementConfigTest {

    @Test
    void shouldProvideRequestedDefaultPercentages() {
        PlayerMovementConfig config = PlayerMovementConfig.defaultConfig();

        assertEquals(50f, config.forwardSpeedPercent());
        assertEquals(80f, config.sprintSpeedPercent());
        assertEquals(30f, config.backwardSpeedPercent());
        assertEquals(50f, config.strafeSpeedPercent());
    }

    @Test
    void shouldConvertPercentagesToWorldSpeed() {
        PlayerMovementConfig config = PlayerMovementConfig.defaultConfig();

        assertEquals(2.5f, config.toWorldSpeed(50f), 0.0001f);
        assertEquals(4f, config.toWorldSpeed(80f), 0.0001f);
        assertEquals(1.5f, config.toWorldSpeed(30f), 0.0001f);
        assertEquals(5f, config.toWorldSpeed(100f), 0.0001f);
    }

    @Test
    void shouldAcceptBoundaryValues() {
        assertDoesNotThrow(() -> new PlayerMovementConfig(0f, 100f, 0f, 100f));
    }

    @Test
    void shouldRejectValuesBelowZero() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementConfig(-1f, 80f, 30f, 50f)
        );
    }

    @Test
    void shouldRejectValuesAboveOneHundred() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementConfig(50f, 101f, 30f, 50f)
        );
    }

    @Test
    void shouldRejectNonFiniteValues() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementConfig(Float.NaN, 80f, 30f, 50f)
        );
    }
}
