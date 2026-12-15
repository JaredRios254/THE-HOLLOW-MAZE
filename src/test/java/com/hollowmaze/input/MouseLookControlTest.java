package com.hollowmaze.input;

import com.hollowmaze.entity.player.PlayerCameraControl;
import com.hollowmaze.entity.player.PlayerCharacter;

import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MouseLookControlTest {

    private InputManager inputManager;
    private PlayerCharacter player;
    private Camera camera;
    private PlayerCameraControl cameraControl;
    private MouseLookControl mouseLookControl;

    @BeforeEach
    void setUp() {

        inputManager = new InputManager(
                new DummyMouseInput(),
                new DummyKeyInput(),
                null,
                null
        );

        player = new PlayerCharacter(
                new Vector3f(2f, 0f, 4f)
        );

        camera = new Camera(1280, 720);

        cameraControl = new PlayerCameraControl(
                camera,
                player
        );

        mouseLookControl = new MouseLookControl(
                inputManager,
                cameraControl
        );
    }

    @AfterEach
    void tearDown() {

        if (mouseLookControl != null) {
            mouseLookControl.destroy();
        }
    }

    @Test
    void shouldRejectNullInputManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new MouseLookControl(
                        null,
                        cameraControl
                )
        );
    }

    @Test
    void shouldRejectNullCameraControl() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new MouseLookControl(
                        inputManager,
                        null
                )
        );
    }

    @Test
    void shouldRegisterAllMouseMappings() {

        assertTrue(inputManager.hasMapping(MouseLookControl.LOOK_LEFT));
        assertTrue(inputManager.hasMapping(MouseLookControl.LOOK_RIGHT));
        assertTrue(inputManager.hasMapping(MouseLookControl.LOOK_UP));
        assertTrue(inputManager.hasMapping(MouseLookControl.LOOK_DOWN));
    }

    @Test
    void shouldUseDefaultSensitivity() {

        assertEquals(
                1.0f,
                mouseLookControl.getSensitivity(),
                0.0001f
        );
    }

    @Test
    void shouldRotateCameraToTheRight() {

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_RIGHT,
                0.5f,
                0.016f
        );

        assertEquals(
                6.2831855f - 0.5f,
                cameraControl.getYaw(),
                0.0002f
        );

        assertTrue(camera.getDirection().x < 0f);
    }

    @Test
    void shouldRotateCameraToTheLeft() {

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_LEFT,
                0.5f,
                0.016f
        );

        assertTrue(
                camera.getDirection().x > 0f
        );
    }

    @Test
    void shouldLookUpWhenMouseMovesUp() {

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_UP,
                0.5f,
                0.016f
        );

        assertTrue(
                camera.getDirection().y > 0f
        );
    }

    @Test
    void shouldLookDownWhenMouseMovesDown() {

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_DOWN,
                0.5f,
                0.016f
        );

        assertTrue(
                camera.getDirection().y < 0f
        );
    }

    @Test
    void shouldRespectConfiguredSensitivity() {

        mouseLookControl.setSensitivity(1f);

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_RIGHT,
                0.5f,
                0.016f
        );

        assertEquals(
                6.2831855f - 0.5f,
                cameraControl.getYaw(),
                0.0002f
        );
    }

    @Test
    void shouldRejectInvalidSensitivity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mouseLookControl.setSensitivity(0f)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> mouseLookControl.setSensitivity(-1f)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> mouseLookControl.setSensitivity(Float.NaN)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> mouseLookControl.setSensitivity(Float.POSITIVE_INFINITY)
        );
    }

    @Test
    void shouldNotRotateWhenDisabled() {

        mouseLookControl.setEnabled(false);

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_RIGHT,
                0.5f,
                0.016f
        );

        assertEquals(
                0f,
                cameraControl.getYaw(),
                0.0001f
        );

        assertFalse(mouseLookControl.isEnabled());
    }

    @Test
    void shouldIgnoreUnknownMappings() {

        assertDoesNotThrow(
                () -> mouseLookControl.onAnalog(
                        "unknown.mouse.mapping",
                        0.5f,
                        0.016f
                )
        );

        assertEquals(
                0f,
                cameraControl.getYaw(),
                0.0001f
        );
    }

    @Test
    void shouldIgnoreZeroOrNegativeValues() {

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_RIGHT,
                0f,
                0.016f
        );

        mouseLookControl.onAnalog(
                MouseLookControl.LOOK_RIGHT,
                -0.5f,
                0.016f
        );

        assertEquals(
                0f,
                cameraControl.getYaw(),
                0.0001f
        );
    }

    @Test
    void shouldRemoveMappingsWhenDestroyed() {

        mouseLookControl.destroy();

        assertFalse(inputManager.hasMapping(MouseLookControl.LOOK_LEFT));
        assertFalse(inputManager.hasMapping(MouseLookControl.LOOK_RIGHT));
        assertFalse(inputManager.hasMapping(MouseLookControl.LOOK_UP));
        assertFalse(inputManager.hasMapping(MouseLookControl.LOOK_DOWN));

        assertTrue(mouseLookControl.isDestroyed());
        assertFalse(mouseLookControl.isEnabled());
    }

    @Test
    void shouldAllowDestroyingMoreThanOnce() {

        assertDoesNotThrow(() -> {
            mouseLookControl.destroy();
            mouseLookControl.destroy();
        });
    }

    @Test
    void shouldRejectDuplicateMappings() {

        assertThrows(
                IllegalStateException.class,
                () -> new MouseLookControl(
                        inputManager,
                        cameraControl
                )
        );
    }
}