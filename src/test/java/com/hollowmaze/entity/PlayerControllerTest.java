
package com.hollowmaze.entity;

import com.hollowmaze.input.GameAction;
import com.hollowmaze.input.InputHandler;
import com.hollowmaze.world.GameMap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerControllerTest {

    private GameMap createMap() {
        return new GameMap(
            "#######",
            "#.....#",
            "#.....#",
            "#.....#",
            "#.....#",
            "#######"
        );
    }

    @Test
    void shouldMoveForwardWhenPressed() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        input.press(GameAction.MOVE_FORWARD);
        controller.update(0.04);

        assertEquals(2.6, player.getX(), 0.0001);
        assertEquals(2.5, player.getY(), 0.0001);
    }

    @Test
    void shouldMoveBackwardWhenPressed() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        input.press(GameAction.MOVE_BACKWARD);
        controller.update(0.04);

        assertEquals(2.4, player.getX(), 0.0001);
    }

    @Test
    void shouldNormalizeDiagonalMovement() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        input.press(GameAction.MOVE_FORWARD);
        input.press(GameAction.STRAFE_RIGHT);

        controller.update(0.04);

        double dx = player.getX() - 2.5;
        double dy = player.getY() - 2.5;

        double distance = Math.sqrt(dx * dx + dy * dy);

        assertEquals(0.1, distance, 0.0001);
    }

    @Test
    void shouldRotatePlayer() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        input.press(GameAction.TURN_RIGHT);
        controller.update(0.04);

        assertEquals(0.088, player.getAngle(), 0.0001);
    }

    @Test
    void shouldRejectNegativeDeltaTime() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        assertThrows(
            IllegalArgumentException.class,
            () -> controller.update(-0.1)
        );
    }

    @Test
    void shouldStopMovementAfterReleasingKey() {

        GameMap map = createMap();
        Player player = new Player(2.5, 2.5, 0);
        InputHandler input = new InputHandler();

        PlayerController controller =
            new PlayerController(player, map, input);

        input.press(GameAction.MOVE_FORWARD);
        controller.update(0.04);

        input.release(GameAction.MOVE_FORWARD);
        controller.update(0.04);

        assertEquals(2.6, player.getX(), 0.0001);
    }
}
