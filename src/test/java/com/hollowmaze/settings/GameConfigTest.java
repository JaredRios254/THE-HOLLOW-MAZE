
package com.hollowmaze.settings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameConfigTest {

    @Test
    void shouldCreateDefaultConfiguration() {
        GameConfig config = GameConfig.defaultConfig();

        assertEquals("THE HOLLOW MAZE", config.title());
        assertEquals(640, config.width());
        assertEquals(360, config.height());
        assertEquals(60, config.targetFps());
    }

    @Test
    void shouldRejectInvalidResolution() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        "THE HOLLOW MAZE",
                        0,
                        360,
                        60
                )
        );
    }

    @Test
    void shouldRejectInvalidFps() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        "THE HOLLOW MAZE",
                        640,
                        360,
                        0
                )
        );
    }

    @Test
    void shouldRejectEmptyTitle() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameConfig(
                        " ",
                        640,
                        360,
                        60
                )
        );
    }
}
