
package com.hollowmaze.entity;

import com.hollowmaze.world.GameMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void shouldMoveInsideWalkableArea() {
        GameMap map = new GameMap(
                "#####",
                "#...#",
                "#...#",
                "#####");

        Player player = new Player(1.5, 1.5, 0);

        player.move(0.5, 0, map);

        assertEquals(2.0, player.getX(), 0.0001);
        assertEquals(1.5, player.getY(), 0.0001);
    }

    @Test
    void shouldNotMoveThroughWall() {
        GameMap map = new GameMap(
                "####",
                "#..#",
                "####");

        Player player = new Player(2.5, 1.5, 0);

        player.move(0.5, 0, map);

        assertEquals(2.5, player.getX(), 0.0001);
        assertEquals(1.5, player.getY(), 0.0001);
    }

    @Test
    void shouldAllowSlidingAlongWall() {
        GameMap map = new GameMap(
                "#####",
                "#...#",
                "#...#",
                "#####");

        Player player = new Player(2.5, 1.5, 0);

        // El desplazamiento horizontal encuentra una pared.
        // El vertical debe seguir permitiéndose.
        player.move(2.0, 0.5, map);

        assertEquals(2.5, player.getX(), 0.0001);
        assertEquals(2.0, player.getY(), 0.0001);
    }

    @Test
    void shouldNormalizeRotation() {
        Player player = new Player(1.5, 1.5, 0);

        player.rotate(Math.PI * 4);

        assertEquals(0, player.getAngle(), 0.0001);
    }

    @Test
    void shouldRejectInvalidPosition() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Player(Double.NaN, 1.5, 0));
    }

    @Test
    void shouldRejectNullMap() {
        Player player = new Player(1.5, 1.5, 0);

        assertThrows(
                IllegalArgumentException.class,
                () -> player.move(1, 0, null));
    }
}
