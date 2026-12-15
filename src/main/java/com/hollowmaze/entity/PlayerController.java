
package com.hollowmaze.entity;

import com.hollowmaze.input.GameAction;
import com.hollowmaze.input.InputHandler;
import com.hollowmaze.world.GameMap;

public final class PlayerController {

    private static final double MOVEMENT_SPEED = 2.5;
    private static final double ROTATION_SPEED = 2.2;
    private static final double MAX_DELTA_TIME = 0.05;

    private final Player player;
    private final GameMap map;
    private final InputHandler input;

    public PlayerController(
        Player player,
        GameMap map,
        InputHandler input
    ) {
        if (player == null || map == null || input == null) {
            throw new IllegalArgumentException(
                "El jugador, mapa y entrada son obligatorios"
            );
        }

        if (!map.isWalkable(player.getX(), player.getY())) {
            throw new IllegalArgumentException(
                "La posición inicial del jugador no es transitable"
            );
        }

        this.player = player;
        this.map = map;
        this.input = input;
    }

    public void update(double deltaTime) {

        if (!Double.isFinite(deltaTime) || deltaTime < 0) {
            throw new IllegalArgumentException(
                "El tiempo de actualización no es válido"
            );
        }

        double dt = Math.min(deltaTime, MAX_DELTA_TIME);

        updateRotation(dt);
        updateMovement(dt);
    }

    private void updateRotation(double deltaTime) {

        double rotation = 0;

        if (input.isPressed(GameAction.TURN_LEFT)) {
            rotation -= ROTATION_SPEED * deltaTime;
        }

        if (input.isPressed(GameAction.TURN_RIGHT)) {
            rotation += ROTATION_SPEED * deltaTime;
        }

        player.rotate(rotation);
    }

    private void updateMovement(double deltaTime) {

        double forward = 0;
        double strafe = 0;

        if (input.isPressed(GameAction.MOVE_FORWARD)) {
            forward += 1;
        }

        if (input.isPressed(GameAction.MOVE_BACKWARD)) {
            forward -= 1;
        }

        if (input.isPressed(GameAction.STRAFE_RIGHT)) {
            strafe += 1;
        }

        if (input.isPressed(GameAction.STRAFE_LEFT)) {
            strafe -= 1;
        }

        if (forward == 0 && strafe == 0) {
            return;
        }

        double length = Math.sqrt(
            forward * forward + strafe * strafe
        );

        forward /= length;
        strafe /= length;

        double angle = player.getAngle();

        double directionX = Math.cos(angle);
        double directionY = Math.sin(angle);

        double rightX = -Math.sin(angle);
        double rightY = Math.cos(angle);

        double velocityX =
            directionX * forward + rightX * strafe;

        double velocityY =
            directionY * forward + rightY * strafe;

        double distance = MOVEMENT_SPEED * deltaTime;

        player.move(
            velocityX * distance,
            velocityY * distance,
            map
        );
    }
}
