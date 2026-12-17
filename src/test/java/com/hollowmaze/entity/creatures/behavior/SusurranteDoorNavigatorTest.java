
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.hollowmaze.world.door.DoorConfig;
import com.hollowmaze.world.door.DoorController;
import com.hollowmaze.world.door.DoorState;
import com.hollowmaze.world.door.DoorSystem;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SusurranteDoorNavigatorTest {

    private GameMap map;
    private CollisionWorld collisionWorld;
    private DoorSystem doorSystem;
    private AtomicReference<Vector3f> position;
    private SusurranteDoorNavigator navigator;

    @BeforeEach
    void setUp() {
        map = new GameMap(
                "#######",
                "#.....#",
                "###.###",
                "#.....#",
                "#######"
        );

        collisionWorld = new CollisionWorld();
        doorSystem = new DoorSystem(collisionWorld);

        position = new AtomicReference<>(
                new Vector3f(1.5f, 0f, 1.5f)
        );

        navigator = new SusurranteDoorNavigator(
                map,
                collisionWorld,
                doorSystem,
                position::get,
                0.30f
        );
    }

    @Test
    void shouldIdentifyAndOpenBlockingDoor() {
        registerDoor("door-1", false);

        Optional<String> result = navigator.requestOpenBlockingDoor(
                new Vector3f(5.5f, 0f, 3.5f)
        );

        assertTrue(result.isPresent());
        assertEquals("door-1", result.orElseThrow());
        assertEquals(
                DoorState.OPENING,
                doorSystem.getState("door-1").orElseThrow()
        );
    }

    @Test
    void shouldNotOpenLockedDoor() {
        registerDoor("door-1", true);

        Optional<String> result = navigator.requestOpenBlockingDoor(
                new Vector3f(5.5f, 0f, 3.5f)
        );

        assertTrue(result.isEmpty());
        assertEquals(
                DoorState.LOCKED,
                doorSystem.getState("door-1").orElseThrow()
        );
        assertTrue(collisionWorld.get("door-1").isPresent());
    }

    @Test
    void shouldRemoveBlockingCollisionAfterDoorOpens() {
        registerDoor("door-1", false);

        Optional<String> result = navigator.requestOpenBlockingDoor(
                new Vector3f(5.5f, 0f, 3.5f)
        );

        assertEquals(Optional.of("door-1"), result);
        assertTrue(collisionWorld.get("door-1").isPresent());

        doorSystem.update(1.2f);

        assertTrue(navigator.isDoorOpen("door-1"));
        assertTrue(collisionWorld.get("door-1").isEmpty());
    }

    @Test
    void shouldNotOpenDoorWhenNormalRouteAlreadyExists() {
        GameMap openMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "#.....#",
                "#######"
        );

        SusurranteDoorNavigator openMapNavigator =
                new SusurranteDoorNavigator(
                        openMap,
                        collisionWorld,
                        doorSystem,
                        position::get,
                        0.30f
                );

        registerDoor("door-1", false);

        Optional<String> result =
                openMapNavigator.requestOpenBlockingDoor(
                        new Vector3f(5.5f, 0f, 1.5f)
                );

        assertTrue(result.isEmpty());
        assertEquals(
                DoorState.CLOSED,
                doorSystem.getState("door-1").orElseThrow()
        );
    }

    @Test
    void shouldOpenConsecutiveDoorsOneAtATime() {
        GameMap corridorMap = new GameMap(
                ".......",
                ".......",
                "......."
        );

        SusurranteDoorNavigator corridorNavigator =
                new SusurranteDoorNavigator(
                        corridorMap,
                        collisionWorld,
                        doorSystem,
                        position::get,
                        0.30f
                );

        Vector3f target = new Vector3f(6.5f, 0f, 1.5f);

        registerDoorAt(
                "door-first",
                false,
                2.5f,
                1.5f,
                0.15f,
                1.5f
        );

        registerDoorAt(
                "door-second",
                false,
                4.5f,
                1.5f,
                0.15f,
                1.5f
        );

        /*
         * Primera solicitud:
         * las dos puertas bloquean el corredor.
         * Debe solicitar primero la más cercana.
         */
        Optional<String> firstRequest =
                corridorNavigator.requestOpenBlockingDoor(target);

        assertEquals(
                Optional.of("door-first"),
                firstRequest
        );

        assertEquals(
                DoorState.OPENING,
                doorSystem.getState("door-first").orElseThrow()
        );

        assertEquals(
                DoorState.CLOSED,
                doorSystem.getState("door-second").orElseThrow()
        );

        /*
         * Mientras la primera puerta sigue cerrándose/abriéndose,
         * la segunda permanece sin solicitar.
         */
        assertTrue(collisionWorld.get("door-first").isPresent());
        assertTrue(collisionWorld.get("door-second").isPresent());

        /*
         * Se completa la apertura de la primera puerta.
         */
        doorSystem.update(1.2f);

        assertEquals(
                DoorState.OPEN,
                doorSystem.getState("door-first").orElseThrow()
        );

        assertTrue(collisionWorld.get("door-first").isEmpty());

        /*
         * Se vuelve a calcular la ruta.
         * La segunda puerta ahora es el siguiente bloqueo.
         */
        Optional<String> secondRequest =
                corridorNavigator.requestOpenBlockingDoor(target);

        assertEquals(
                Optional.of("door-second"),
                secondRequest
        );

        assertEquals(
                DoorState.OPENING,
                doorSystem.getState("door-second").orElseThrow()
        );

        assertEquals(
                DoorState.OPEN,
                doorSystem.getState("door-first").orElseThrow()
        );

        /*
         * Se completa la segunda apertura.
         */
        doorSystem.update(1.2f);

        assertEquals(
                DoorState.OPEN,
                doorSystem.getState("door-second").orElseThrow()
        );

        assertTrue(collisionWorld.get("door-first").isEmpty());
        assertTrue(collisionWorld.get("door-second").isEmpty());

        /*
         * Con ambas puertas abiertas ya no debe solicitar
         * ninguna apertura adicional.
         */
        assertTrue(
                corridorNavigator.requestOpenBlockingDoor(target).isEmpty()
        );
    }

    @Test
    void shouldIgnoreIrrelevantDoorWhenSelectingBlockingDoor() {
        GameMap corridorMap = new GameMap(
                ".......",
                ".......",
                "......."
        );

        SusurranteDoorNavigator corridorNavigator =
                new SusurranteDoorNavigator(
                        corridorMap,
                        collisionWorld,
                        doorSystem,
                        position::get,
                        0.30f
                );

        registerDoorAt(
                "door-irrelevant",
                false,
                2.5f,
                0.5f,
                0.15f,
                0.15f
        );

        registerDoorAt(
                "door-blocking",
                false,
                4.5f,
                1.5f,
                0.15f,
                1.5f
        );

        Optional<String> result =
                corridorNavigator.requestOpenBlockingDoor(
                        new Vector3f(6.5f, 0f, 1.5f)
                );

        assertEquals(
                Optional.of("door-blocking"),
                result
        );

        assertEquals(
                DoorState.CLOSED,
                doorSystem.getState("door-irrelevant").orElseThrow()
        );

        assertEquals(
                DoorState.OPENING,
                doorSystem.getState("door-blocking").orElseThrow()
        );
    }

    private void registerDoor(String id, boolean locked) {
        registerDoorAt(
                id,
                locked,
                3.5f,
                2.5f,
                0.45f,
                0.45f
        );
    }

    private void registerDoorAt(
            String id,
            boolean locked,
            float centerX,
            float centerZ,
            float halfWidth,
            float halfDepth
    ) {
        DoorController controller = new DoorController(
                new DoorConfig(id, 1.2f, 1f, locked)
        );

        CollisionBox box = new CollisionBox(
                id,
                CollisionMode.SOLID,
                centerX,
                centerZ,
                halfWidth,
                halfDepth
        );

        doorSystem.register(controller, box);
    }
}
