
package com.hollowmaze.world.door;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DoorSystemTest {

    private CollisionWorld collisionWorld;
    private DoorSystem doorSystem;

    @BeforeEach
    void setUp() {
        collisionWorld = new CollisionWorld();
        doorSystem = new DoorSystem(collisionWorld);
    }

    @Test
    void shouldRegisterClosedDoorAsSolidCollision() {
        CollisionBox box = createDoorBox("door-1");
        DoorController controller = createDoor("door-1");

        doorSystem.register(controller, box);

        assertEquals(1, collisionWorld.size());
        assertEquals(box, collisionWorld.get("door-1").orElseThrow());
        assertEquals(DoorState.CLOSED, controller.getState());
    }

    @Test
    void shouldKeepCollisionDuringOpening() {
        CollisionBox box = createDoorBox("door-1");
        doorSystem.register(createDoor("door-1"), box);

        assertTrue(doorSystem.requestOpen("door-1"));

        assertEquals(DoorState.OPENING,
                doorSystem.getState("door-1").orElseThrow());
        assertTrue(collisionWorld.get("door-1").isPresent());
    }

    @Test
    void shouldRemoveCollisionOnlyWhenDoorIsFullyOpen() {
        CollisionBox box = createDoorBox("door-1");
        doorSystem.register(createDoor("door-1"), box);

        doorSystem.requestOpen("door-1");

        doorSystem.update(1.19f);

        assertTrue(collisionWorld.get("door-1").isPresent());

        doorSystem.update(0.02f);

        assertEquals(DoorState.OPEN,
                doorSystem.getState("door-1").orElseThrow());
        assertTrue(collisionWorld.get("door-1").isEmpty());
    }

    @Test
    void shouldRestoreCollisionWhenDoorStartsClosing() {
        CollisionBox box = createDoorBox("door-1");
        doorSystem.register(createDoor("door-1"), box);

        doorSystem.requestOpen("door-1");
        doorSystem.update(1.2f);

        assertTrue(collisionWorld.get("door-1").isEmpty());

        assertTrue(doorSystem.requestClose("door-1"));

        assertEquals(DoorState.CLOSING,
                doorSystem.getState("door-1").orElseThrow());
        assertEquals(box, collisionWorld.get("door-1").orElseThrow());
    }

    @Test
    void shouldKeepLockedDoorSolid() {
        CollisionBox box = createDoorBox("door-1");
        DoorController controller = new DoorController(
                new DoorConfig("door-1", 1.2f, 1f, true)
        );

        doorSystem.register(controller, box);

        assertEquals(DoorState.LOCKED, controller.getState());
        assertFalse(doorSystem.requestOpen("door-1"));
        assertTrue(collisionWorld.get("door-1").isPresent());
        assertFalse(doorSystem.getOpenableDoorCollisionIds()
                .contains("door-1"));
    }

    @Test
    void shouldUnlockDoorWithoutRemovingCollision() {
        CollisionBox box = createDoorBox("door-1");
        DoorController controller = new DoorController(
                new DoorConfig("door-1", 1.2f, 1f, true)
        );

        doorSystem.register(controller, box);

        assertTrue(doorSystem.unlock("door-1"));

        assertEquals(DoorState.CLOSED, controller.getState());
        assertTrue(collisionWorld.get("door-1").isPresent());
        assertTrue(doorSystem.getOpenableDoorCollisionIds()
                .contains("door-1"));
    }

    @Test
    void shouldRejectDuplicateDoorRegistration() {
        CollisionBox box = createDoorBox("door-1");

        doorSystem.register(createDoor("door-1"), box);

        assertThrows(
                IllegalArgumentException.class,
                () -> doorSystem.register(createDoor("door-1"), box)
        );
    }

    @Test
    void shouldRejectDifferentCollisionWithSameId() {
        collisionWorld.registerBox(
                "door-1",
                CollisionMode.SOLID,
                10f,
                10f,
                1f,
                1f
        );

        CollisionBox differentBox = createDoorBox("door-1");

        assertThrows(
                IllegalArgumentException.class,
                () -> doorSystem.register(
                        createDoor("door-1"),
                        differentBox
                )
        );
    }

    @Test
    void shouldClearOnlyItsOwnDoorCollisions() {
        CollisionBox doorBox = createDoorBox("door-1");
        CollisionBox externalBox = new CollisionBox(
                "external",
                CollisionMode.SOLID,
                8f,
                8f,
                0.5f,
                0.5f
        );

        doorSystem.register(createDoor("door-1"), doorBox);
        collisionWorld.register(externalBox);

        doorSystem.clear();

        assertTrue(collisionWorld.get("door-1").isEmpty());
        assertEquals(
                externalBox,
                collisionWorld.get("external").orElseThrow()
        );
        assertEquals(1, collisionWorld.size());
        assertTrue(doorSystem.getDoorIds().isEmpty());
    }

    private static DoorController createDoor(String id) {
        return new DoorController(DoorConfig.developmentConfig(id));
    }

    private static CollisionBox createDoorBox(String id) {
        return new CollisionBox(
                id,
                CollisionMode.SOLID,
                3.5f,
                2.5f,
                0.45f,
                0.45f
        );
    }
}
