package com.hollowmaze.entity.player;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;
import com.hollowmaze.input.InputBindings;
import com.hollowmaze.settings.PlayerMovementConfig;
import com.hollowmaze.systems.noise.MovementSoundConfig;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseEventType;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.hollowmaze.systems.survival.stamina.StaminaSystem;
import com.hollowmaze.world.CollisionWorld;
import com.hollowmaze.world.GameMap;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerMovementFootstepEventTest {

    private PlayerCharacter player;
    private GameInputHandler inputHandler;
    private NoiseEventDispatcher dispatcher;
    private PlayerMovementControl movementControl;

    private final GameMap map = new GameMap(
            "########", "#......#", "#......#", "#......#",
            "#......#", "#......#", "#......#", "########"
    );

    @BeforeEach
    void setUp() {
        player = new PlayerCharacter(new Vector3f(3.5f, 0f, 3.5f));
        PlayerCameraControl cameraControl = new PlayerCameraControl(new Camera(1280, 720), player);
        InputManager inputManager = new InputManager(
                new DummyMouseInput(), new DummyKeyInput(), null, null
        );
        inputHandler = new GameInputHandler(inputManager, new InputBindings());
        dispatcher = new NoiseEventDispatcher();
        movementControl = new PlayerMovementControl(
                player, cameraControl, inputHandler, map,
                PlayerMovementConfig.defaultConfig(), new CollisionWorld(),
                new StaminaSystem(), new NoiseSystem(), dispatcher,
                MovementSoundConfig.defaultConfig()
        );
    }

    @AfterEach
    void tearDown() {
        if (inputHandler != null) {
            inputHandler.destroy();
        }
    }

    @Test
    void walkingPublishesFootstepOnlyAfterConfiguredDistance() {
        press(InputAction.MOVE_FORWARD, true);
        for (int i = 0; i < 10; i++) movementControl.update(0.05f);
        assertEquals(0, dispatcher.getPendingEventCount());
        for (int i = 0; i < 3; i++) movementControl.update(0.05f);
        assertEquals(1, dispatcher.getPendingEventCount());
        assertEquals(NoiseEventType.FOOTSTEP, dispatcher.getPendingEvents().getFirst().type());
        assertEquals(18f, dispatcher.getPendingEvents().getFirst().intensity());
    }

    @Test
    void runningUsesItsOwnShorterStepDistanceAndLouderProfile() {
        press(InputAction.MOVE_FORWARD, true);
        press(InputAction.SPRINT, true);
        for (int i = 0; i < 5; i++) movementControl.update(0.05f);
        assertEquals(1, dispatcher.getPendingEventCount());
        assertEquals(32f, dispatcher.getPendingEvents().getFirst().intensity());
        assertEquals(10f, dispatcher.getPendingEvents().getFirst().detectionRadius());
    }

    @Test
    void blockedMovementDoesNotCreateFootstepEvents() {
        player.setPosition(new Vector3f(3.5f, 0f, 6.8f));
        press(InputAction.MOVE_FORWARD, true);
        for (int i = 0; i < 20; i++) movementControl.update(0.05f);
        assertEquals(0, dispatcher.getPendingEventCount());
    }

    @Test
    void eventOriginIsPlayerWorldPosition() {
        Vector3f initialPosition = player.getPosition();
        press(InputAction.MOVE_FORWARD, true);
        for (int i = 0; i < 13; i++) movementControl.update(0.05f);
        assertEquals(1, dispatcher.getPendingEventCount());

        Vector3f travelled = player.getPosition().subtract(initialPosition);
        Vector3f expectedOrigin = initialPosition.add(
                travelled.normalize().mult(1.4f)
        );
        Vector3f origin = dispatcher.getPendingEvents().getFirst().origin();
        assertTrue(origin.distance(expectedOrigin) < 0.0001f);
    }

    private void press(InputAction action, boolean pressed) {
        inputHandler.onAction("hollowmaze.action." + action.name(), pressed, 0f);
    }
}
