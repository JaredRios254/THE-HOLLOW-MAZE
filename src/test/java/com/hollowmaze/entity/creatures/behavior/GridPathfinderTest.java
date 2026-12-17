
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GridPathfinderTest {

    private CollisionWorld collisionWorld;

    @BeforeEach
    void setUp() {
        collisionWorld = new CollisionWorld();
    }

    @Test
    void shouldFindPathAroundStructuralWall() {
        GameMap map = new GameMap(
                ".....",
                ".###.",
                ".....");

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        Vector3f destination = new Vector3f(4.5f, 0f, 1.5f);

        List<Vector3f> path = pathfinder.findPath(
                new Vector3f(0.5f, 0f, 1.5f),
                destination,
                0.2f).orElseThrow();

        assertFalse(path.isEmpty());

        for (Vector3f waypoint : path) {
            assertTrue(map.isWalkable(
                    waypoint.x,
                    waypoint.z));
        }

        assertTrue(
                path.stream().anyMatch(
                        waypoint -> waypoint.z != 1.5f),
                "La ruta debe rodear la pared estructural.");

        assertEquals(
                destination,
                path.get(path.size() - 1));
    }

    @Test
    void shouldNotCutBlockedDiagonalCorner() {
        GameMap map = new GameMap(
                ".#",
                "#.");

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        Optional<List<Vector3f>> path = pathfinder.findPath(
                new Vector3f(0.5f, 0f, 0.5f),
                new Vector3f(1.5f, 0f, 1.5f),
                0.2f);

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldAvoidSolidCollisionVolumes() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                ".....");

        collisionWorld.registerBox(
                "test.obstacle",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.4f,
                0.4f);

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        List<Vector3f> path = pathfinder.findPath(
                new Vector3f(0.5f, 0f, 1.5f),
                new Vector3f(4.5f, 0f, 1.5f),
                0.1f).orElseThrow();

        assertTrue(
                path.stream().anyMatch(
                        point -> point.z != 1.5f));
    }

    @Test
    void shouldResolveBlockedDestinationToNearestWalkableCell() {
        GameMap map = new GameMap(
                ".....",
                ".###.",
                ".....");

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        List<Vector3f> path = pathfinder.findPath(
                new Vector3f(0.5f, 0f, 0.5f),
                new Vector3f(2.5f, 0f, 1.5f),
                0.2f).orElseThrow();

        assertFalse(path.isEmpty());

        assertEquals(
                new Vector3f(2.5f, 0f, 0.5f),
                path.get(path.size() - 1));
    }

    @Test
    void shouldReturnEmptyPathWhenStartAndDestinationShareCell() {
        GameMap map = new GameMap("...");

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        List<Vector3f> path = pathfinder.findPath(
                new Vector3f(0.2f, 0f, 0.3f),
                new Vector3f(0.8f, 0f, 0.7f),
                0.2f).orElseThrow();

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldReturnEmptyWhenNoRouteExists() {
        GameMap map = new GameMap(
                "#####",
                "#.#.#",
                "#####");

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        Optional<List<Vector3f>> path = pathfinder.findPath(
                new Vector3f(1.5f, 0f, 1.5f),
                new Vector3f(3.5f, 0f, 1.5f),
                0.2f);

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldFindPathWhenStartCellCenterIsBlockedButRealPositionIsValid() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                ".....");

        collisionWorld.registerBox(
                "test.start.obstacle",
                CollisionMode.SOLID,
                1.5f,
                1.5f,
                0.2f,
                0.4f);

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        Vector3f start = new Vector3f(1.05f, 0f, 1.5f);

        assertTrue(
                GridOccupancy.canOccupy(
                        map,
                        collisionWorld,
                        start.x,
                        start.z,
                        0.1f));

        assertFalse(
                collisionWorld.canOccupy(
                        1.5f,
                        1.5f,
                        0.1f));

        List<Vector3f> path = pathfinder.findPath(
                start,
                new Vector3f(4.5f, 0f, 1.5f),
                0.1f).orElseThrow();

        assertFalse(path.isEmpty());

        assertTrue(
                path.stream().anyMatch(point -> point.x < 1.5f),
                "La ruta debe poder salir de la celda inicial por el lado libre.");

        for (Vector3f waypoint : path) {
            assertTrue(
                    collisionWorld.canOccupy(
                            waypoint.x,
                            waypoint.z,
                            0.1f),
                    "Ningún punto de la ruta debe atravesar el obstáculo.");
        }
    }

    @Test
    void shouldNotFindPathThroughSolidBarrierFromBlockedStartCell() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                ".....",
                ".....",
                ".....");

        collisionWorld.registerBox(
                "test.full.barrier",
                CollisionMode.SOLID,
                2.5f,
                2.5f,
                0.15f,
                3f);

        GridPathfinder pathfinder = new GridPathfinder(map, collisionWorld);

        Vector3f start = new Vector3f(2.05f, 0f, 2.5f);

        assertTrue(
                GridOccupancy.canOccupy(
                        map,
                        collisionWorld,
                        start.x,
                        start.z,
                        0.2f));

        assertFalse(
                collisionWorld.canOccupy(
                        2.5f,
                        2.5f,
                        0.2f));

        Optional<List<Vector3f>> path = pathfinder.findPath(
                start,
                new Vector3f(3.5f, 0f, 2.5f),
                0.2f);

        assertTrue(
                path.isEmpty(),
                "A* no debe atravesar la barrera para alcanzar el otro lado.");
    }

    @Test
    void shouldRejectInvalidCollisionRadius() {
        GridPathfinder pathfinder = new GridPathfinder(
                new GameMap("..."),
                collisionWorld);

        assertThrows(
                IllegalArgumentException.class,
                () -> pathfinder.findPath(
                        new Vector3f(0.5f, 0f, 0.5f),
                        new Vector3f(2.5f, 0f, 0.5f),
                        0f));
    }
}
