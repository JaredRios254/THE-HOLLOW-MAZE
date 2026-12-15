
package com.hollowmaze.settings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EngineConfigTest {

    @Test
    void shouldCreateDefaultConfiguration() {

        EngineConfig config = EngineConfig.defaultConfig();

        assertEquals("THE HOLLOW MAZE", config.title());
        assertEquals(1280, config.width());
        assertEquals(720, config.height());
        assertEquals(144, config.targetFps());
        assertTrue(config.vSync());
        assertFalse(config.fullscreen());
    }

    @Test
    void shouldRejectEmptyTitle() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new EngineConfig(
                        "",
                        1280,
                        720,
                        144,
                        true,
                        false
                )
        );
    }

    @Test
    void shouldRejectInvalidResolution() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new EngineConfig(
                        "THE HOLLOW MAZE",
                        0,
                        720,
                        144,
                        true,
                        false
                )
        );
    }

    @Test
    void shouldRejectInvalidFps() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new EngineConfig(
                        "THE HOLLOW MAZE",
                        1280,
                        720,
                        0,
                        true,
                        false
                )
        );
    }

    @Test
    void shouldAllowValidConfiguration() {

        EngineConfig config = new EngineConfig(
                "THE HOLLOW MAZE",
                1920,
                1080,
                120,
                false,
                true
        );

        assertEquals(1920, config.width());
        assertEquals(1080, config.height());
        assertEquals(120, config.targetFps());
        assertFalse(config.vSync());
        assertTrue(config.fullscreen());
    }
}
