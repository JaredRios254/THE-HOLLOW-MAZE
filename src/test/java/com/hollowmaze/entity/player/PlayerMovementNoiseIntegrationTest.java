package com.hollowmaze.entity.player;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;
import com.hollowmaze.input.InputBindings;
import com.hollowmaze.settings.PlayerMovementConfig;
import com.hollowmaze.systems.noise.NoiseAction;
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

class PlayerMovementNoiseIntegrationTest {

    private PlayerCharacter player;
    private PlayerCameraControl cameraControl;
    private GameInputHandler inputHandler;
    private NoiseSystem noiseSystem;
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
        player = new PlayerCharacter(new Vector3f(2.5f, 0f, 2.5f));
        cameraControl = new PlayerCameraControl(new Camera(1280, 720), player);

        InputManager inputManager = new InputManager(
                new DummyMouseInput(), new DummyKeyInput(), null, null
        );
        inputHandler = new GameInputHandler(inputManager, new InputBindings());
        noiseSystem = new NoiseSystem();
        movementControl = new PlayerMovementControl(
                player,
                cameraControl,
                inputHandler,
                map,
                PlayerMovementConfig.defaultConfig(),
                new CollisionWorld(),
                new StaminaSystem(),
                noiseSystem
        );
    }

    @AfterEach
    void tearDown() {
        if (inputHandler != null) {
            inputHandler.destroy();
        }
    }

    @Test
    void walkingAddsTwoNoisePointsPerSecondOnlyWhenPlayerActuallyMoves() {
        press(InputAction.MOVE_FORWARD, true);

        movementControl.update(0.05f);

        assertEquals(0.1f, noiseSystem.getCurrentNoise(), 0.0001f);
        assertTrue(player.getPosition().distanceSquared(new Vector3f(2.5f, 0f, 2.5f)) > 0f);
    }

    @Test
    void sprintingAddsFiveNoisePointsPerSecond() {
        press(InputAction.MOVE_FORWARD, true);
        press(InputAction.SPRINT, true);

        movementControl.update(0.05f);

        assertEquals(0.25f, noiseSystem.getCurrentNoise(), 0.0001f);
    }

    @Test
    void stationaryPlayerAllowsNoiseToDecay() {
        noiseSystem.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 20f);

        movementControl.update(0.05f);

        assertEquals(20f - (20f / 2.3f) * 0.05f,
                noiseSystem.getCurrentNoise(), 0.0001f);
    }

    @Test
    void movementPreventsDecayDuringTheSameUpdate() {
        noiseSystem.addActionNoise(NoiseAction.CAUSE_ACCIDENT, 20f);
        press(InputAction.MOVE_FORWARD, true);

        movementControl.update(0.05f);

        assertEquals(20.1f, noiseSystem.getCurrentNoise(), 0.0001f);
    }

    private void press(InputAction action, boolean pressed) {
        inputHandler.onAction("hollowmaze.action." + action.name(), pressed, 0f);
    }
}
