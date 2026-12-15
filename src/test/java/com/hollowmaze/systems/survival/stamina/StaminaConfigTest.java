package com.hollowmaze.systems.survival.stamina;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StaminaConfigTest {

    @Test
    void shouldProvideAgreedDefaultValues() {
        StaminaConfig config = StaminaConfig.defaultConfig();
        assertEquals(100f, config.maximumStamina());
        assertEquals(5f, config.sprintDrainPerSecond());
        assertEquals(10f, config.recoveryPerSecond());
        assertEquals(5f, config.exhaustedRecoveryPerSecond());
        assertEquals(0.75f, config.recoveryDelaySeconds());
    }

    @Test
    void shouldRejectInvalidMaximumAndRates() {
        assertThrows(IllegalArgumentException.class,
                () -> new StaminaConfig(0f, 5f, 10f, 5f, 0.75f));
        assertThrows(IllegalArgumentException.class,
                () -> new StaminaConfig(100f, -1f, 10f, 5f, 0.75f));
        assertThrows(IllegalArgumentException.class,
                () -> new StaminaConfig(100f, 5f, 0f, 5f, 0.75f));
        assertThrows(IllegalArgumentException.class,
                () -> new StaminaConfig(100f, 5f, 10f, 0f, 0.75f));
    }

    @Test
    void shouldRejectInvalidDelay() {
        assertThrows(IllegalArgumentException.class,
                () -> new StaminaConfig(100f, 5f, 10f, 5f, -0.1f));
    }
}
