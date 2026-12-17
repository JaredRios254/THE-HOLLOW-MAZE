
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.entity.creatures.susurrante.SusurranteMovementConfig;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SusurranteMovementControllerTest {

    private static final SusurranteMovementConfig CONFIG = new SusurranteMovementConfig(
            1.8f,
            0.30f,
            0.10f,
            0.025f);

    private static final GameMap OPEN_MAP = new GameMap(
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####");

    @Test
    void shouldMoveTowardsDestinationAndArrive() {
        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                OPEN_MAP,
                collisionWorld,
                position);

        assertEquals(
                SusurranteMovementController.MovementStatus.MOVING,
                controller.setDestination(
                        new Vector3f(3.5f, 0f, 1.5f)));

        controller.update(1f);

        assertTrue(position.get().x > 1.5f);
        assertTrue(position.get().x < 3.5f);

        controller.update(1f);

        assertEquals(
                SusurranteMovementController.MovementStatus.ARRIVED,
                controller.getStatus());

        assertEquals(
                3.5f,
                position.get().x,
                0.0001f);
    }

    @Test
    void shouldFollowPathAroundStructuralWall() {
        GameMap map = new GameMap(
                "#######",
                "#.....#",
                "#.###.#",
                "#.....#",
                "#######");

        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                map,
                collisionWorld,
                position);

        assertEquals(
                SusurranteMovementController.MovementStatus.MOVING,
                controller.setDestination(
                        new Vector3f(5.5f, 0f, 1.5f)));

        for (int i = 0; i < 300
                && controller.isMoving(); i++) {

            controller.update(0.05f);

            Vector3f current = position.get();

            assertTrue(
                    GridOccupancy.canOccupy(
                            map,
                            collisionWorld,
                            current.x,
                            current.z,
                            CONFIG.collisionRadius()));
        }

        assertEquals(
                SusurranteMovementController.MovementStatus.ARRIVED,
                controller.getStatus());

        assertEquals(
                5.5f,
                position.get().x,
                0.0001f);
    }

    @Test
    void shouldStopWhenDynamicObstacleBlocksMovement() {
        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                OPEN_MAP,
                collisionWorld,
                position);

        controller.setDestination(
                new Vector3f(3.5f, 0f, 1.5f));

        collisionWorld.registerBox(
                "test.obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.20f,
                0.20f);

        assertEquals(
                SusurranteMovementController.MovementStatus.BLOCKED,
                controller.update(0.5f));

        // Debe haber avanzado antes de encontrar el obstáculo.
        assertTrue(position.get().x > 1.5f);

        // Debe detenerse antes de atravesar el obstáculo.
        assertTrue(position.get().x <= 2.0001f);
    }

    @Test
    void shouldReturnNoPathWhenDestinationIsUnreachable() {
        GameMap map = new GameMap(
                "#######",
                "#..#..#",
                "#..#..#",
                "#..#..#",
                "#######");

        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                map,
                collisionWorld,
                position);

        assertEquals(
                SusurranteMovementController.MovementStatus.NO_PATH,
                controller.setDestination(
                        new Vector3f(5.5f, 0f, 1.5f)));

        assertEquals(
                1.5f,
                position.get().x,
                0.0001f);
    }

    @Test
    void shouldArriveImmediatelyWhenAlreadyInDestinationCell() {
        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                OPEN_MAP,
                collisionWorld,
                position);

        assertEquals(
                SusurranteMovementController.MovementStatus.ARRIVED,
                controller.setDestination(
                        new Vector3f(1.8f, 0f, 1.8f)));
    }

    @Test
    void shouldClearDestinationAndStop() {
        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                OPEN_MAP,
                collisionWorld,
                position);

        controller.setDestination(
                new Vector3f(3.5f, 0f, 1.5f));

        controller.clearDestination();

        assertEquals(
                SusurranteMovementController.MovementStatus.IDLE,
                controller.getStatus());

        assertTrue(controller.getDestination().isEmpty());
        assertTrue(controller.getRemainingWaypoints().isEmpty());
    }

    @Test
    void shouldRejectNegativeDeltaTime() {
        CollisionWorld collisionWorld = new CollisionWorld();

        AtomicReference<Vector3f> position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f));

        SusurranteMovementController controller = createController(
                OPEN_MAP,
                collisionWorld,
                position);

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.update(-0.1f));
    }

    private SusurranteMovementController createController(
            GameMap map,
            CollisionWorld collisionWorld,
            AtomicReference<Vector3f> position) {
        GridPathfinder pathfinder = new GridPathfinder(
                map,
                collisionWorld);

        return new SusurranteMovementController(
                pathfinder,
                map,
                collisionWorld,
                () -> position.get().clone(),
                newPosition -> position.set(newPosition.clone()),
                CONFIG);
    }
}
