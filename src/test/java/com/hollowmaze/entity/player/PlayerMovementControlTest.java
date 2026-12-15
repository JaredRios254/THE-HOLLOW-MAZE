package com.hollowmaze.entity.player;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;
import com.hollowmaze.input.InputBindings;
import com.hollowmaze.world.GameMap;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.CollisionMode;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.math.FastMath;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerMovementControlTest {

    private static final float TEST_MOVEMENT_DISTANCE = 0.125f;

    private PlayerCharacter player;
    private PlayerCameraControl cameraControl;
    private GameInputHandler inputHandler;
    private PlayerMovementControl movementControl;

    private final GameMap map = new GameMap(
            "#######",
            "#.....#",
            "#.....#",
            "#######",
            "#.....#",
            "#.....#",
            "#######"
    );

    @BeforeEach
    void setUp() {

        player = new PlayerCharacter(
                new Vector3f(2.5f, 0f, 2.5f)
        );

        Camera camera = new Camera(1280, 720);

        cameraControl = new PlayerCameraControl(
                camera,
                player
        );

        InputManager inputManager = new InputManager(
                new DummyMouseInput(),
                new DummyKeyInput(),
                null,
                null
        );

        inputHandler = new GameInputHandler(
                inputManager,
                new InputBindings()
        );

        movementControl = new PlayerMovementControl(
                player,
                cameraControl,
                inputHandler,
                map
        );
    }

    @AfterEach
    void tearDown() {

        if (inputHandler != null) {
            inputHandler.destroy();
        }
    }

    @Test
    void shouldRejectNullDependencies() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        null,
                        cameraControl,
                        inputHandler,
                        map
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        player,
                        null,
                        inputHandler,
                        map
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        player,
                        cameraControl,
                        null,
                        map
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        player,
                        cameraControl,
                        inputHandler,
                        null
                )
        );
 
        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        player,
                        cameraControl,
                        inputHandler,
                        map,
                        com.hollowmaze.settings.PlayerMovementConfig.defaultConfig(),
                        new CollisionWorld(),
                        null
                )
        );
    }

    @Test
    void shouldRejectInitialPositionOutsideWalkableArea() {

        PlayerCharacter invalidPlayer =
                new PlayerCharacter(
                        new Vector3f(0.5f, 0f, 0.5f)
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> new PlayerMovementControl(
                        invalidPlayer,
                        cameraControl,
                        inputHandler,
                        map
                )
        );
    }

    @Test
    void shouldMoveForwardAccordingToCameraDirection() {

        Vector3f initialPosition = player.getPosition();
        Vector3f expectedDirection = getHorizontalDirection(
                cameraControl.getCamera().getDirection()
        ).normalizeLocal();

        press(InputAction.MOVE_FORWARD);

        movementControl.update(0.05f);

        Vector3f expectedPosition = initialPosition.add(
                expectedDirection.mult(TEST_MOVEMENT_DISTANCE)
        );

        assertPositionEquals(
                expectedPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldMoveBackwardAccordingToCameraDirection() {

        Vector3f initialPosition = player.getPosition();
        Vector3f expectedDirection = getHorizontalDirection(
                cameraControl.getCamera().getDirection()
        ).normalizeLocal();

        press(InputAction.MOVE_BACKWARD);

        movementControl.update(0.05f);

        Vector3f expectedPosition = initialPosition.subtract(
                expectedDirection.mult(0.075f)
        );

        assertPositionEquals(
                expectedPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldStrafeLeftAlongCameraLeftDirection() {

        Vector3f initialPosition = player.getPosition();
        Vector3f expectedDirection = getHorizontalDirection(
                cameraControl.getCamera().getLeft()
        ).normalizeLocal();

        press(InputAction.STRAFE_LEFT);

        movementControl.update(0.05f);

        Vector3f expectedPosition = initialPosition.add(
                expectedDirection.mult(TEST_MOVEMENT_DISTANCE)
        );

        assertPositionEquals(
                expectedPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldStrafeRightOppositeToCameraLeftDirection() {

        Vector3f initialPosition = player.getPosition();
        Vector3f expectedDirection = getHorizontalDirection(
                cameraControl.getCamera().getLeft()
        ).normalizeLocal();

        press(InputAction.STRAFE_RIGHT);

        movementControl.update(0.05f);

        Vector3f expectedPosition = initialPosition.subtract(
                expectedDirection.mult(TEST_MOVEMENT_DISTANCE)
        );

        assertPositionEquals(
                expectedPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldNormalizeDiagonalMovement() {

        press(InputAction.MOVE_FORWARD);
        press(InputAction.STRAFE_LEFT);

        Vector3f initialPosition = player.getPosition();

        movementControl.update(0.05f);

        Vector3f finalPosition = player.getPosition();

        float deltaX = finalPosition.x - initialPosition.x;
        float deltaZ = finalPosition.z - initialPosition.z;

        float distance = (float) Math.sqrt(
                deltaX * deltaX + deltaZ * deltaZ
        );

        assertEquals(
                movementControl.getMovementSpeed() * 0.05f,
                distance,
                0.0001f
        );
    }

    @Test
    void shouldMoveAccordingToCameraOrientation() {

        cameraControl.rotate(
                FastMath.HALF_PI,
                0f
        );

        Vector3f initialPosition = player.getPosition();
        Vector3f expectedDirection = getHorizontalDirection(
                cameraControl.getCamera().getDirection()
        ).normalizeLocal();

        press(InputAction.MOVE_FORWARD);

        movementControl.update(0.05f);

        Vector3f expectedPosition = initialPosition.add(
                expectedDirection.mult(TEST_MOVEMENT_DISTANCE)
        );

        assertPositionEquals(
                expectedPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldPreventMovementThroughWalls() {

        press(InputAction.MOVE_FORWARD);

        for (int i = 0; i < 10; i++) {
            movementControl.update(0.05f);
        }

        assertEquals(
                2.7f,
                player.getPosition().z,
                0.0002f
        );
    }



    @Test
    void shouldApproachTheShortFaceOfAWallWithoutExtraClearance() {
        GameMap shortWallMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "##.####",
                "#.....#",
                "#.....#",
                "#######"
        );
        PlayerCharacter shortWallPlayer = new PlayerCharacter(
                new Vector3f(2.5f, 0f, 3.5f)
        );
        PlayerCameraControl shortWallCamera = new PlayerCameraControl(
                new Camera(1280, 720),
                shortWallPlayer
        );
        shortWallCamera.rotate(FastMath.HALF_PI, 0f);
        PlayerMovementControl shortWallMovement = new PlayerMovementControl(
                shortWallPlayer,
                shortWallCamera,
                inputHandler,
                shortWallMap
        );

        press(InputAction.MOVE_FORWARD);
        for (int i = 0; i < 10; i++) {
            shortWallMovement.update(0.05f);
        }

        assertEquals(
                2.7f,
                shortWallPlayer.getPosition().x,
                0.0002f,
                "El personaje debe poder acercarse hasta el radio real de colisión."
        );
    }

    @Test
    void shouldNotClipThroughAnIsolatedWallCorner() {
        GameMap cornerMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "#..#..#",
                "#.....#",
                "#.....#",
                "#######"
        );
        PlayerCharacter cornerPlayer = new PlayerCharacter(
                new Vector3f(2.5f, 0f, 2.5f)
        );
        PlayerCameraControl cornerCamera = new PlayerCameraControl(
                new Camera(1280, 720),
                cornerPlayer
        );
        PlayerMovementControl cornerMovement = new PlayerMovementControl(
                cornerPlayer,
                cornerCamera,
                inputHandler,
                cornerMap
        );

        press(InputAction.MOVE_FORWARD);
        press(InputAction.STRAFE_LEFT);
        for (int i = 0; i < 20; i++) {
            cornerMovement.update(0.05f);
        }

        float distanceX = 3f - cornerPlayer.getPosition().x;
        float distanceZ = 3f - cornerPlayer.getPosition().z;
        float distanceToCorner = (float) Math.sqrt(
                distanceX * distanceX + distanceZ * distanceZ
        );

        assertTrue(
                distanceToCorner >= cornerPlayer.getRadius() - 0.001f,
                "El jugador no debe penetrar la esquina de la pared."
        );
    }

    @Test
    void shouldSlideAlongWalls() {

        press(InputAction.MOVE_FORWARD);
        press(InputAction.STRAFE_LEFT);

        for (int i = 0; i < 6; i++) {
            movementControl.update(0.05f);
        }

        assertTrue(
                player.getPosition().x > 2.5f,
                "El personaje debe desplazarse lateralmente junto a la pared."
        );

        assertEquals(
                2.699f,
                player.getPosition().z,
                0.001f
        );
    }

    @Test
    void shouldStopWhenMovementKeyIsReleased() {

        press(InputAction.MOVE_FORWARD);

        movementControl.update(0.05f);

        release(InputAction.MOVE_FORWARD);

        Vector3f positionAfterRelease =
                player.getPosition();

        movementControl.update(0.05f);

        assertEquals(
                positionAfterRelease,
                player.getPosition()
        );
    }

    @Test
    void shouldNotMoveWithZeroDeltaTime() {

        press(InputAction.MOVE_FORWARD);

        Vector3f initialPosition = player.getPosition();

        movementControl.update(0f);

        assertEquals(
                initialPosition,
                player.getPosition()
        );
    }

    @Test
    void shouldRejectInvalidDeltaTime() {

        assertThrows(
                IllegalArgumentException.class,
                () -> movementControl.update(-0.1f)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> movementControl.update(Float.NaN)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> movementControl.update(Float.POSITIVE_INFINITY)
        );
    }

    @Test
    void shouldLimitMaximumDeltaTime() {

        press(InputAction.MOVE_FORWARD);

        movementControl.update(1f);

        assertEquals(
                2.625f,
                player.getPosition().z,
                0.0002f
        );
    }


    @Test
    void shouldUseConfiguredPercentageSpeeds() {
        assertEquals(50f, movementControl.getForwardSpeedPercent(), 0.0001f);
        assertEquals(80f, movementControl.getSprintSpeedPercent(), 0.0001f);
        assertEquals(30f, movementControl.getBackwardSpeedPercent(), 0.0001f);
        assertEquals(50f, movementControl.getStrafeSpeedPercent(), 0.0001f);

        assertEquals(2.5f, movementControl.getForwardSpeed(), 0.0001f);
        assertEquals(4f, movementControl.getSprintSpeed(), 0.0001f);
        assertEquals(1.5f, movementControl.getBackwardSpeed(), 0.0001f);
        assertEquals(2.5f, movementControl.getStrafeSpeed(), 0.0001f);
    }

    @Test
    void shouldSprintAtFourWorldUnitsPerSecond() {
        Vector3f initial = player.getPosition();
        press(InputAction.MOVE_FORWARD);
        press(InputAction.SPRINT);

        movementControl.update(0.05f);

        assertEquals(0.2f, player.getPosition().z - initial.z, 0.0001f);
    }

    @Test
    void shouldMoveBackwardAtOnePointFiveWorldUnitsPerSecond() {
        Vector3f initial = player.getPosition();
        press(InputAction.MOVE_BACKWARD);

        movementControl.update(0.05f);

        assertEquals(-0.075f, player.getPosition().z - initial.z, 0.0001f);
    }

    @Test
    void shouldStrafeAtTwoPointFiveWorldUnitsPerSecond() {
        Vector3f initial = player.getPosition();
        press(InputAction.STRAFE_LEFT);

        movementControl.update(0.05f);

        float dx = player.getPosition().x - initial.x;
        float dz = player.getPosition().z - initial.z;
        assertEquals(0.125f, (float) Math.sqrt(dx * dx + dz * dz), 0.0001f);
    }

    @Test
    void shouldStopAtSolidInteractableObjectCollider() {
        GameMap openMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "#.....#",
                "#.....#",
                "#.....#",
                "#######"
        );
        PlayerCharacter testPlayer = new PlayerCharacter(new Vector3f(3.5f, 0f, 1.5f));
        PlayerCameraControl testCamera = new PlayerCameraControl(new Camera(1280, 720), testPlayer);
        CollisionWorld collisionWorld = new CollisionWorld();
        collisionWorld.registerBox(
                "test-cabinet", CollisionMode.SOLID,
                3.5f, 3.5f, 0.4f, 0.4f
        );
        PlayerMovementControl testMovement = new PlayerMovementControl(
                testPlayer, testCamera, inputHandler, openMap,
                com.hollowmaze.settings.PlayerMovementConfig.defaultConfig(),
                collisionWorld
        );

        press(InputAction.MOVE_FORWARD);
        for (int i = 0; i < 20; i++) {
            testMovement.update(0.05f);
        }

        assertTrue(testPlayer.getPosition().z <= 2.81f);
        assertTrue(testPlayer.getPosition().z >= 2.77f);
    }

    @Test
    void shouldWalkThroughPassThroughObjectCollider() {
        GameMap openMap = new GameMap(
                "#######",
                "#.....#",
                "#.....#",
                "#.....#",
                "#.....#",
                "#.....#",
                "#######"
        );
        PlayerCharacter testPlayer = new PlayerCharacter(new Vector3f(3.5f, 0f, 1.5f));
        PlayerCameraControl testCamera = new PlayerCameraControl(new Camera(1280, 720), testPlayer);
        CollisionWorld collisionWorld = new CollisionWorld();
        collisionWorld.registerBox(
                "test-document", CollisionMode.PASS_THROUGH,
                3.5f, 2.5f, 0.15f, 0.08f
        );
        PlayerMovementControl testMovement = new PlayerMovementControl(
                testPlayer, testCamera, inputHandler, openMap,
                com.hollowmaze.settings.PlayerMovementConfig.defaultConfig(),
                collisionWorld
        );

        press(InputAction.MOVE_FORWARD);
        testMovement.update(0.05f);

        assertEquals(1.625f, testPlayer.getPosition().z, 0.0002f);
    }

    @Test
    void shouldDrainStaminaWhenSprintingForward() {
        press(InputAction.MOVE_FORWARD);
        press(InputAction.SPRINT);

        movementControl.update(0.05f);

        assertEquals(
                99.75f,
                movementControl.getStaminaSystem().getCurrentStamina(),
                0.0001f
        );
    }

    @Test
    void shouldNotDrainStaminaWhenSprintingKeyIsPressedWithoutForwardMovement() {
        press(InputAction.STRAFE_LEFT);
        press(InputAction.SPRINT);

        movementControl.update(0.05f);

        assertEquals(
                100f,
                movementControl.getStaminaSystem().getCurrentStamina(),
                0.0001f
        );
    }

    @Test
    void shouldRecoverStaminaWhileThePlayerIsStationary() {
        press(InputAction.MOVE_FORWARD);
        press(InputAction.SPRINT);

        for (int i = 0; i < 20; i++) {
            movementControl.update(0.05f);
        }

        assertEquals(
                95f,
                movementControl.getStaminaSystem().getCurrentStamina(),
                0.0001f
        );

        release(InputAction.MOVE_FORWARD);
        release(InputAction.SPRINT);

        for (int i = 0; i < 15; i++) {
            movementControl.update(0.05f);
        }
        for (int i = 0; i < 10; i++) {
            movementControl.update(0.05f);
        }

        assertEquals(
                100f,
                movementControl.getStaminaSystem().getCurrentStamina(),
                0.0001f
        );
    }

    @Test
    void shouldUseWalkingSpeedUntilExhaustedStaminaReturnsToFull() {
        movementControl.getStaminaSystem().update(20f, true);
        movementControl.getStaminaSystem().update(19.9f, false);

        assertEquals(
                99.5f,
                movementControl.getStaminaSystem().getCurrentStamina(),
                0.0001f
        );
        assertFalse(movementControl.getStaminaSystem().canSprint());

        Vector3f initial = player.getPosition();
        press(InputAction.MOVE_FORWARD);
        press(InputAction.SPRINT);
        movementControl.update(0.05f);

        assertEquals(
                0.125f,
                player.getPosition().z - initial.z,
                0.0001f
        );
    }

    private Vector3f getHorizontalDirection(Vector3f direction) {

        return new Vector3f(
                direction.x,
                0f,
                direction.z
        );
    }

    private void assertPositionEquals(
            Vector3f expected,
            Vector3f actual
    ) {
        assertEquals(expected.x, actual.x, 0.0001f);
        assertEquals(expected.y, actual.y, 0.0001f);
        assertEquals(expected.z, actual.z, 0.0001f);
    }

    private void press(InputAction action) {

        inputHandler.onAction(
                "hollowmaze.action." + action.name(),
                true,
                0f
        );
    }

    private void release(InputAction action) {

        inputHandler.onAction(
                "hollowmaze.action." + action.name(),
                false,
                0f
        );
    }
}