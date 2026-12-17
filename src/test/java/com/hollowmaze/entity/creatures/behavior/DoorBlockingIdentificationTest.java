
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DoorBlockingIdentificationTest {

    private static final float COLLISION_RADIUS = 0.20f;

    private static final Vector3f START =
            new Vector3f(1.5f, 0f, 2.5f);

    private static final Vector3f TARGET =
            new Vector3f(5.5f, 0f, 2.5f);

    private static final GameMap CORRIDOR_MAP = new GameMap(
            "#######",
            "#..#..#",
            "#.....#",
            "#..#..#",
            "#######"
    );

    @Test
    void shouldIdentifyTheDoorBlockingTheOnlyRoute() {
        CollisionWorld world = createWorldWithBlockingDoor();

        DoorRouteProbe probe = new DoorRouteProbe(
                CORRIDOR_MAP,
                world
        );

        Optional<String> blockingDoor = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of("door-main")
        );

        assertTrue(blockingDoor.isPresent());
        assertEquals("door-main", blockingDoor.get());
    }

    @Test
    void shouldNotIdentifyADoorThatDoesNotRestoreAPath() {
        CollisionWorld world = createWorldWithBlockingDoor();

        world.registerBox(
                "door-decoy",
                CollisionMode.SOLID,
                1.5f,
                1.5f,
                0.35f,
                0.35f
        );

        DoorRouteProbe probe = new DoorRouteProbe(
                CORRIDOR_MAP,
                world
        );

        Optional<String> blockingDoor = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of("door-decoy")
        );

        assertTrue(blockingDoor.isEmpty());
    }

    @Test
    void shouldNotIdentifyADoorWhenANormalPathAlreadyExists() {
        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door-main",
                CollisionMode.SOLID,
                3.5f,
                2.5f,
                0.45f,
                0.45f
        );

        GameMap openMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "#.....#",
                "#######"
        );

        DoorRouteProbe probe = new DoorRouteProbe(
                openMap,
                world
        );

        Optional<String> blockingDoor = probe.findBlockingDoor(
                START,
                TARGET,
                COLLISION_RADIUS,
                List.of("door-main")
        );

        assertTrue(blockingDoor.isEmpty());
    }

    @Test
    void shouldPreserveOtherCollisionsWhenTestingADoor() {
        CollisionWorld world = createWorldWithBlockingDoor();

        world.registerBox(
                "furniture",
                CollisionMode.SOLID,
                2.5f,
                1.5f,
                0.30f,
                0.30f
        );

        DoorRouteProbe probe = new DoorRouteProbe(
                CORRIDOR_MAP,
                world
        );

        Optional<List<Vector3f>> alternativePath =
                probe.findPathIgnoringDoor(
                        START,
                        TARGET,
                        COLLISION_RADIUS,
                        "door-main"
                );

        assertTrue(alternativePath.isPresent());

        assertEquals(2, world.size());
        assertTrue(world.get("door-main").isPresent());
        assertTrue(world.get("furniture").isPresent());
    }

    @Test
    void shouldRejectUnknownDoorIdentifiers() {
        CollisionWorld world = new CollisionWorld();

        DoorRouteProbe probe = new DoorRouteProbe(
                CORRIDOR_MAP,
                world
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> probe.findBlockingDoor(
                        START,
                        TARGET,
                        COLLISION_RADIUS,
                        List.of("missing-door")
                )
        );
    }

    @Test
    void shouldReturnEmptyWhenThereAreNoDoorCandidates() {
        DoorRouteProbe probe = new DoorRouteProbe(
                CORRIDOR_MAP,
                createWorldWithBlockingDoor()
        );

        assertTrue(
                probe.findBlockingDoor(
                        START,
                        TARGET,
                        COLLISION_RADIUS,
                        List.of()
                ).isEmpty()
        );
    }

    private CollisionWorld createWorldWithBlockingDoor() {
        CollisionWorld world = new CollisionWorld();

        world.registerBox(
                "door-main",
                CollisionMode.SOLID,
                3.5f,
                2.5f,
                0.45f,
                0.45f
        );

        return world;
    }
}
