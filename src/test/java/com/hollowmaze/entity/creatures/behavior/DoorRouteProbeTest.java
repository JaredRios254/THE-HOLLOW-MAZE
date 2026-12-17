
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DoorRouteProbeTest {

    private static final Vector3f START =
            new Vector3f(0.5f, 0f, 1.5f);

    private static final Vector3f TARGET =
            new Vector3f(4.5f, 0f, 1.5f);

    private static final float COLLISION_RADIUS = 0.2f;

    @Test
    void shouldFindPathWhenIgnoringTheBlockingDoor() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<List<Vector3f>> path = probe.findPathIgnoringDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                "door.test"
        );

        assertTrue(path.isPresent());
        assertFalse(path.get().isEmpty());
    }

    @Test
    void shouldNotModifyOriginalCollisionWorld() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        probe.findPathIgnoringDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                "door.test"
        );

        assertEquals(1, world.size());
        assertFalse(world.canOccupy(
                2.5f,
                1.5f,
                COLLISION_RADIUS
        ));
    }

    @Test
    void shouldKeepOtherObstaclesSolid() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        world.registerBox(
                "obstacle.test",
                CollisionMode.SOLID,
                3.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<List<Vector3f>> path = probe.findPathIgnoringDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                "door.test"
        );

        assertTrue(path.isEmpty());
    }

    @Test
    void shouldRejectUnknownDoorIdentifier() {
        DoorRouteProbe probe = new DoorRouteProbe(
                new GameMap("....."),
                new CollisionWorld()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> probe.findPathIgnoringDoor(
                        new Vector3f(0.5f, 0f, 0.5f),
                        new Vector3f(4.5f, 0f, 0.5f),
                        COLLISION_RADIUS,
                        "door.missing"
                )
        );
    }

    @Test
    void shouldRejectBlankDoorIdentifier() {
        DoorRouteProbe probe = new DoorRouteProbe(
                new GameMap("....."),
                new CollisionWorld()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> probe.findPathIgnoringDoor(
                        new Vector3f(0.5f, 0f, 0.5f),
                        new Vector3f(4.5f, 0f, 0.5f),
                        COLLISION_RADIUS,
                        " "
                )
        );
    }

    @Test
    void shouldPreserveStructuralWallsWhenIgnoringDoor() {
        GameMap map = new GameMap(
                ".....",
                ".###.",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                0.5f,
                0.15f,
                0.4f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<List<Vector3f>> path = probe.findPathIgnoringDoor(
                START,
                new Vector3f(4.5f, 0f, 1.5f),
                COLLISION_RADIUS,
                "door.test"
        );

        assertTrue(path.isPresent());
        assertFalse(path.get().isEmpty());

        assertTrue(
                path.get().stream().anyMatch(
                        point -> point.z != 1.5f
                ),
                "La ruta debe desviarse de la fila bloqueada."
        );

        for (Vector3f waypoint : path.get()) {
            assertTrue(
                    map.isWalkable(waypoint.x, waypoint.z),
                    "La ruta no debe atravesar paredes estructurales."
            );
        }
    }

    @Test
    void shouldIdentifyTheOnlyDoorThatRestoresThePath() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.useful",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        world.registerBox(
                "door.irrelevant",
                CollisionMode.SOLID,
                4.5f,
                0.5f,
                0.15f,
                0.15f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<String> result = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of(
                        "door.irrelevant",
                        "door.useful"
                )
        );

        assertEquals(
                Optional.of("door.useful"),
                result
        );

        assertEquals(2, world.size());
    }

    @Test
    void shouldIdentifyFirstDoorWhenTwoConsecutiveDoorsAreRequired() {
        GameMap map = new GameMap(
                ".......",
                ".......",
                "......."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.first",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        world.registerBox(
                "door.second",
                CollisionMode.SOLID,
                4.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Vector3f target = new Vector3f(6.5f, 0f, 1.5f);

        assertTrue(
                new GridPathfinder(map, world)
                        .findPath(START, target, COLLISION_RADIUS)
                        .isEmpty()
        );

        assertTrue(
                probe.findPathIgnoringDoor(
                        START,
                        target,
                        COLLISION_RADIUS,
                        "door.first"
                ).isEmpty()
        );

        assertTrue(
                probe.findPathIgnoringDoor(
                        START,
                        target,
                        COLLISION_RADIUS,
                        "door.second"
                ).isEmpty()
        );

        Optional<String> result = probe.findBlockingDoor(
                START,
                target,
                COLLISION_RADIUS,
                List.of("door.second", "door.first")
        );

        assertEquals(
                Optional.of("door.first"),
                result
        );

        assertEquals(2, world.size());
    }

    @Test
    void shouldReturnEmptyWhenNoDoorCombinationRestoresThePath() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        world.registerBox(
                "obstacle.test",
                CollisionMode.SOLID,
                3.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<String> result = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of("door.test")
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotSelectDoorWhenNormalPathAlreadyExists() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                0.5f,
                0.15f,
                0.15f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<String> result = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of("door.test")
        );

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldRejectUnknownDoorInCandidateCollection() {
        DoorRouteProbe probe = new DoorRouteProbe(
                new GameMap(
                        ".....",
                        ".....",
                        "....."
                ),
                new CollisionWorld()
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> probe.findBlockingDoor(
                        START,
                        TARGET,
                        COLLISION_RADIUS,
                        List.of("door.missing")
                )
        );
    }

    @Test
    void shouldIgnoreDuplicateCandidates() {
        GameMap map = new GameMap(
                ".....",
                ".....",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.test",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<String> result = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of(
                        "door.test",
                        "door.test"
                )
        );

        assertEquals(
                Optional.of("door.test"),
                result
        );
    }

    @Test
    void shouldReturnEmptyWhenStructuralWallsBlockEveryDoorCombination() {
        GameMap map = new GameMap(
                ".....",
                "#####",
                "....."
        );

        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door.first",
                CollisionMode.SOLID,
                1.5f,
                0.5f,
                0.15f,
                0.15f
        );

        world.registerBox(
                "door.second",
                CollisionMode.SOLID,
                3.5f,
                2.5f,
                0.15f,
                0.15f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Optional<String> result = probe.findBlockingDoor(
                new Vector3f(0.5f, 0f, 0.5f),
                new Vector3f(4.5f, 0f, 2.5f),
                COLLISION_RADIUS,
                List.of("door.first", "door.second")
        );

        assertTrue(result.isEmpty());

        assertEquals(
                2,
                world.size()
        );
    }

    @Test
    void shouldPreferRouteWithFewerClosedDoors() {
        GameMap map = new GameMap(
                "#########",
                "#.......#",
                "#.#####.#",
                "#.......#",
                "#########"
        );

        CollisionWorld world = new CollisionWorld();

        /*
         * Recorrido superior: requiere abrir dos puertas.
         */
        world.registerBox(
                "door.upper.first",
                CollisionMode.SOLID,
                3.5f,
                1.5f,
                0.15f,
                0.45f
        );

        world.registerBox(
                "door.upper.second",
                CollisionMode.SOLID,
                5.5f,
                1.5f,
                0.15f,
                0.45f
        );

        /*
         * Recorrido inferior: requiere abrir solamente una puerta.
         */
        world.registerBox(
                "door.lower.only",
                CollisionMode.SOLID,
                4.5f,
                3.5f,
                0.15f,
                0.45f
        );

        DoorRouteProbe probe = new DoorRouteProbe(map, world);

        Vector3f start = new Vector3f(
                1.5f,
                0f,
                2.5f
        );

        Vector3f target = new Vector3f(
                7.5f,
                0f,
                2.5f
        );

        assertTrue(
                new GridPathfinder(map, world)
                        .findPath(
                                start,
                                target,
                                COLLISION_RADIUS
                        )
                        .isEmpty(),
                "Los dos recorridos deben estar bloqueados inicialmente."
        );

        Optional<String> result = probe.findBlockingDoor(
                start,
                target,
                COLLISION_RADIUS,
                List.of(
                        "door.upper.first",
                        "door.upper.second",
                        "door.lower.only"
                )
        );

        assertEquals(
                Optional.of("door.lower.only"),
                result,
                "Debe preferir el recorrido que requiere menos aperturas."
        );

        assertEquals(
                3,
                world.size(),
                "La planificación no debe modificar el mundo original."
        );
    }
}
