
package com.hollowmaze.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameMapTest {

    private final GameMap map = new GameMap(
        "#####",
        "#...#",
        "#.#.#",
        "#...#",
        "#####"
    );

    @Test
    void shouldReturnCorrectDimensions() {
        assertEquals(5, map.getWidth());
        assertEquals(5, map.getHeight());
    }

    @Test
    void shouldRecognizeWalkableTiles() {
        assertTrue(map.isWalkable(1.5, 1.5));
    }

    @Test
    void shouldRecognizeWalls() {
        assertFalse(map.isWalkable(0.5, 0.5));
    }

    @Test
    void shouldRejectCoordinatesOutsideMap() {
        assertFalse(map.isWalkable(-1, 1));
        assertFalse(map.isWalkable(10, 10));
    }

    @Test
    void shouldReturnCorrectTile() {
        assertEquals('#', map.getTile(0, 0));
        assertEquals('.', map.getTile(1, 1));
    }

    @Test
    void shouldRejectInvalidMap() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new GameMap("#####", "#..")
        );
    }
}
