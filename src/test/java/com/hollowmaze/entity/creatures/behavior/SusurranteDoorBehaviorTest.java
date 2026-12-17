
package com.hollowmaze.entity.creatures.behavior;

import com.hollowmaze.entity.creatures.susurrante.SusurranteBehaviorConfig;
import com.hollowmaze.entity.creatures.susurrante.SusurranteMovementConfig;
import com.hollowmaze.systems.noise.HearingComponent;
import com.hollowmaze.systems.noise.HearingProfile;
import com.hollowmaze.systems.noise.NoiseEvent;
import com.hollowmaze.systems.noise.NoiseEventRegistry;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.world.CollisionBox;
import com.hollowmaze.world.CollisionMode;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.hollowmaze.world.door.DoorConfig;
import com.hollowmaze.world.door.DoorController;
import com.hollowmaze.world.door.DoorState;
import com.hollowmaze.world.door.DoorSystem;
import com.jme3.math.Vector3f;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SusurranteDoorBehaviorTest {

    private static final String DOOR_ID = "test.susurrante.door";

    private static final String FIRST_DOOR_ID = "test.susurrante.door.first";

    private static final String SECOND_DOOR_ID = "test.susurrante.door.second";

    private static final Vector3f START_POSITION =
            new Vector3f(1.5f, 0f, 1.5f);

    private static final Vector3f SOUND_POSITION =
            new Vector3f(5.5f, 0f, 3.5f);

    private static final Vector3f CLOSER_SOUND_POSITION =
            new Vector3f(1.5f, 0f, 1.5f);

    private static final float DELTA_TIME = 0.1f;

    @Test
    void shouldOpenBlockingDoorAndResumeMovementAfterHearingSound() {

        Fixture fixture = new Fixture();

        fixture.registry.register(createNoiseEvent(
                1L,
                SOUND_POSITION,
                30f,
                20f));

        waitForDoorOpening(fixture);

        assertEquals(
                Optional.of(DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId(),
                "El Susurrante debe identificar la puerta que bloquea su ruta.");

        assertEquals(
                Optional.of(DoorState.OPENING),
                fixture.doorSystem.getState(DOOR_ID),
                "La puerta debe comenzar a abrirse.");

        assertTrue(
                fixture.collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe mantenerse mientras la puerta se abre.");

        completeDoorOpening(fixture);

        assertTrue(
                fixture.doorSystem.isOpen(DOOR_ID),
                "La puerta debe haber completado su apertura.");

        assertTrue(
                fixture.collisionWorld.get(DOOR_ID).isEmpty(),
                "La colisión debe retirarse al quedar abierta.");

        assertTrue(
                fixture.behaviorController.getWaitingForDoorId().isEmpty(),
                "El Susurrante ya no debe esperar a la puerta.");

        assertTrue(
                fixture.movementController.isMoving(),
                "El Susurrante debe reanudar el desplazamiento.");
    }

    @Test
    void shouldNotOpenDoorWhenSoundCannotBeHeard() {

        Fixture fixture = new Fixture();

        fixture.registry.register(createNoiseEvent(
                2L,
                SOUND_POSITION,
                80f,
                1f));

        for (int i = 0; i < 5; i++) {
            fixture.behaviorController.update(DELTA_TIME);
        }

        assertTrue(
                fixture.behaviorController.getWaitingForDoorId().isEmpty(),
                "No debe existir una puerta pendiente de apertura.");

        assertEquals(
                Optional.of(DoorState.CLOSED),
                fixture.doorSystem.getState(DOOR_ID),
                "La puerta debe permanecer cerrada.");

        assertTrue(
                fixture.collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe permanecer registrada.");

        assertFalse(
                fixture.movementController.isMoving(),
                "No debe desplazarse hacia un sonido que no percibe.");
    }

    @Test
    void shouldAbandonDoorWaitingWhenACloserSoundIsDetected() {

        Fixture fixture = new Fixture();

        fixture.registry.register(createNoiseEvent(
                3L,
                SOUND_POSITION,
                30f,
                20f));

        waitForDoorOpening(fixture);

        assertEquals(
                Optional.of(DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId(),
                "Debe estar esperando la apertura de la primera puerta.");

        fixture.registry.register(createNoiseEvent(
                4L,
                CLOSER_SOUND_POSITION,
                30f,
                20f));

        fixture.behaviorController.update(DELTA_TIME);

        assertTrue(
                fixture.behaviorController.getWaitingForDoorId().isEmpty(),
                "Debe abandonar la espera de la puerta del objetivo anterior.");

        assertEquals(
                4L,
                fixture.behaviorController.getCurrentTargetId(),
                "Debe seleccionar el sonido nuevo, que está más cerca.");
    }

    @Test
    void shouldRequestDoorReopeningWhenItStartsClosing() {

        Fixture fixture = new Fixture();

        fixture.registry.register(createNoiseEvent(
                5L,
                SOUND_POSITION,
                30f,
                20f));

        waitForDoorOpening(fixture);

        assertEquals(
                Optional.of(DoorState.OPENING),
                fixture.doorSystem.getState(DOOR_ID));

        assertTrue(
                fixture.doorSystem.requestClose(DOOR_ID),
                "La puerta debe aceptar la solicitud de cierre.");

        assertEquals(
                Optional.of(DoorState.CLOSING),
                fixture.doorSystem.getState(DOOR_ID),
                "La puerta debe comenzar a cerrarse.");

        fixture.behaviorController.update(DELTA_TIME);

        assertEquals(
                Optional.of(DoorState.OPENING),
                fixture.doorSystem.getState(DOOR_ID),
                "El Susurrante debe solicitar que la puerta vuelva a abrirse.");

        assertEquals(
                Optional.of(DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId(),
                "Debe continuar esperando a que la puerta sea transitable.");

        assertTrue(
                fixture.collisionWorld.get(DOOR_ID).isPresent(),
                "La colisión debe permanecer mientras la puerta no esté abierta.");

        assertFalse(
                fixture.movementController.isMoving(),
                "No debe atravesar una puerta que todavía no está abierta.");
    }

    @Test
    void shouldRecoverWhenWaitingDoorBecomesUnavailable() {

        Fixture fixture = new Fixture();

        fixture.registry.register(createNoiseEvent(
                6L,
                SOUND_POSITION,
                30f,
                20f));

        waitForDoorOpening(fixture);

        assertEquals(
                Optional.of(DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId());

        fixture.doorSystem.clear();

        assertTrue(
                fixture.doorSystem.getState(DOOR_ID).isEmpty(),
                "La puerta debe dejar de estar disponible.");

        fixture.behaviorController.update(DELTA_TIME);

        assertTrue(
                fixture.behaviorController.getWaitingForDoorId().isEmpty(),
                "No debe continuar esperando una puerta inexistente.");

        assertTrue(
                fixture.behaviorController.isRecoveringRoute(),
                "Debe activar la recuperación de ruta.");
    }

    @Test
    void shouldOpenConsecutiveDoorsAutomaticallyAndResumeInvestigation() {

        Fixture fixture = new Fixture(true);

        fixture.registry.register(createNoiseEvent(
                7L,
                new Vector3f(5.5f, 0f, 1.5f),
                30f,
                20f));

        /*
         * Primera puerta:
         * El Susurrante debe detectar el bloqueo y solicitar
         * la apertura de la puerta más cercana.
         */
        waitForDoorOpening(fixture);

        assertEquals(
                Optional.of(FIRST_DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId(),
                "Debe esperar primero a la puerta más cercana.");

        assertEquals(
                Optional.of(DoorState.OPENING),
                fixture.doorSystem.getState(FIRST_DOOR_ID));

        assertEquals(
                Optional.of(DoorState.CLOSED),
                fixture.doorSystem.getState(SECOND_DOOR_ID),
                "La segunda puerta todavía no debe abrirse.");

        assertFalse(
                fixture.movementController.isMoving(),
                "No debe desplazarse mientras espera la primera puerta.");

        /*
         * Se completa la primera apertura.
         * El comportamiento debe recalcular la ruta y detectar
         * automáticamente que la segunda puerta sigue bloqueando.
         */
        fixture.doorSystem.update(1.2f);
        fixture.behaviorController.update(DELTA_TIME);

        assertEquals(
                Optional.of(DoorState.OPEN),
                fixture.doorSystem.getState(FIRST_DOOR_ID));

        assertTrue(
                fixture.collisionWorld.get(FIRST_DOOR_ID).isEmpty(),
                "La primera puerta debe dejar de bloquear el recorrido.");

        assertEquals(
                Optional.of(SECOND_DOOR_ID),
                fixture.behaviorController.getWaitingForDoorId(),
                "Debe comenzar a esperar automáticamente a la segunda puerta.");

        assertEquals(
                Optional.of(DoorState.OPENING),
                fixture.doorSystem.getState(SECOND_DOOR_ID),
                "La segunda puerta debe comenzar a abrirse.");

        assertFalse(
                fixture.movementController.isMoving(),
                "No debe atravesar la segunda puerta antes de abrirse.");

        /*
         * Se completa la segunda apertura.
         */
        fixture.doorSystem.update(1.2f);
        fixture.behaviorController.update(DELTA_TIME);

        assertEquals(
                Optional.of(DoorState.OPEN),
                fixture.doorSystem.getState(SECOND_DOOR_ID));

        assertTrue(
                fixture.collisionWorld.get(FIRST_DOOR_ID).isEmpty());

        assertTrue(
                fixture.collisionWorld.get(SECOND_DOOR_ID).isEmpty());

        assertTrue(
                fixture.behaviorController.getWaitingForDoorId().isEmpty(),
                "Ya no debe esperar a ninguna puerta.");

        assertFalse(
                fixture.behaviorController.isRecoveringRoute(),
                "No debe permanecer en recuperación cuando existe una ruta.");

        assertTrue(
                fixture.movementController.isMoving(),
                "Debe reanudar el desplazamiento hacia el sonido.");

        assertEquals(
                7L,
                fixture.behaviorController.getCurrentTargetId(),
                "Debe conservar el objetivo sonoro original durante ambas aperturas.");
    }

    private static void waitForDoorOpening(Fixture fixture) {

        for (int i = 0; i < 5; i++) {

            fixture.behaviorController.update(DELTA_TIME);

            if (fixture.behaviorController
                    .getWaitingForDoorId()
                    .isPresent()) {
                return;
            }
        }
    }

    private static void completeDoorOpening(Fixture fixture) {

        for (int i = 0; i < 14; i++) {

            fixture.doorSystem.update(DELTA_TIME);
            fixture.behaviorController.update(DELTA_TIME);
        }
    }

    private static NoiseEvent createNoiseEvent(
            long id,
            Vector3f origin,
            float intensity,
            float detectionRadius) {
        return new NoiseEvent(
                id,
                NoiseEventType.FOOTSTEP,
                intensity,
                detectionRadius,
                origin,
                20f);
    }

    private static final class Fixture {

        private final GameMap map;
        private final CollisionWorld collisionWorld;
        private final NoiseEventRegistry registry;
        private final DoorSystem doorSystem;

        private final Vector3f[] position = {
                START_POSITION.clone()
        };

        private final SusurranteMovementController movementController;
        private final SusurranteBehaviorController behaviorController;

        private Fixture() {
            this(false);
        }

        private Fixture(boolean consecutiveDoors) {

            if (consecutiveDoors) {
                map = new GameMap(
                        "#######",
                        "#.....#",
                        "#######");
            } else {
                map = new GameMap(
                        "#######",
                        "#.....#",
                        "###.###",
                        "#.....#",
                        "#######");
            }

            collisionWorld = new CollisionWorld();
            registry = new NoiseEventRegistry();

            doorSystem = new DoorSystem(collisionWorld);

            if (consecutiveDoors) {
                registerDoor(
                        FIRST_DOOR_ID,
                        2.5f,
                        1.5f,
                        0.15f,
                        0.45f);

                registerDoor(
                        SECOND_DOOR_ID,
                        4.5f,
                        1.5f,
                        0.15f,
                        0.45f);
            } else {
                registerDoor(
                        DOOR_ID,
                        3.5f,
                        2.5f,
                        0.45f,
                        0.45f);
            }

            SusurranteMovementConfig movementConfig =
                    SusurranteMovementConfig.developmentConfig();

            movementController = new SusurranteMovementController(
                    new GridPathfinder(map, collisionWorld),
                    map,
                    collisionWorld,
                    this::getPosition,
                    this::setPosition,
                    movementConfig);

            HearingComponent hearingComponent = new HearingComponent(
                    registry,
                    new HearingProfile(2f, 1f),
                    this::getPosition);

            NoiseTargetSelector targetSelector = new NoiseTargetSelector(
                    hearingComponent,
                    this::getPosition);

            SusurranteDoorNavigator doorNavigator =
                    new SusurranteDoorNavigator(
                            map,
                            collisionWorld,
                            doorSystem,
                            this::getPosition,
                            movementConfig.collisionRadius());

            behaviorController = new SusurranteBehaviorController(
                    targetSelector,
                    movementController,
                    SusurranteBehaviorConfig.developmentConfig(),
                    doorNavigator);
        }

        private void registerDoor(
                String id,
                float centerX,
                float centerZ,
                float halfWidth,
                float halfDepth) {

            DoorController doorController = new DoorController(
                    new DoorConfig(
                            id,
                            1.2f,
                            1f,
                            false));

            doorSystem.register(
                    doorController,
                    new CollisionBox(
                            id,
                            CollisionMode.SOLID,
                            centerX,
                            centerZ,
                            halfWidth,
                            halfDepth));
        }

        private Vector3f getPosition() {
            return position[0].clone();
        }

        private void setPosition(Vector3f newPosition) {
            position[0] = newPosition.clone();
        }
    }
}
