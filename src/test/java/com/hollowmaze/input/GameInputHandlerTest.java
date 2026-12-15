package com.hollowmaze.input;

import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameInputHandlerTest {

    private InputManager inputManager;
    private InputBindings inputBindings;
    private GameInputHandler inputHandler;

    @BeforeEach
    void setUp() {

        inputManager = new InputManager(
                new DummyMouseInput(),
                new DummyKeyInput(),
                null,
                null
        );

        inputBindings = new InputBindings();
        inputHandler = new GameInputHandler(
                inputManager,
                inputBindings
        );
    }

    @AfterEach
    void tearDown() {

        if (inputHandler != null) {
            inputHandler.destroy();
        }
    }

    @Test
    void shouldRejectNullInputManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameInputHandler(null, inputBindings)
        );
    }

    @Test
    void shouldRejectNullInputBindings() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameInputHandler(inputManager, null)
        );
    }

    @Test
    void shouldInitializeSuccessfully() {

        assertTrue(inputHandler.isInitialized());
    }

    @Test
    void shouldRegisterAllActionMappings() {

        for (InputAction action : InputAction.values()) {

            String mappingName =
                    "hollowmaze.action." + action.name();

            assertTrue(inputManager.hasMapping(mappingName));
        }
    }

    @Test
    void shouldInitializeAllActionsAsReleased() {

        for (InputAction action : InputAction.values()) {
            assertFalse(inputHandler.isPressed(action));
        }
    }

    @Test
    void shouldUpdateActionWhenPressed() {

        String mappingName =
                "hollowmaze.action.MOVE_FORWARD";

        inputHandler.onAction(mappingName, true, 0f);

        assertTrue(
                inputHandler.isPressed(InputAction.MOVE_FORWARD)
        );
    }

    @Test
    void shouldUpdateActionWhenReleased() {

        String mappingName =
                "hollowmaze.action.MOVE_FORWARD";

        inputHandler.onAction(mappingName, true, 0f);
        inputHandler.onAction(mappingName, false, 0f);

        assertFalse(
                inputHandler.isPressed(InputAction.MOVE_FORWARD)
        );
    }

    @Test
    void shouldIgnoreUnknownMapping() {

        assertDoesNotThrow(
                () -> inputHandler.onAction(
                        "unknown.mapping",
                        true,
                        0f
                )
        );
    }

    @Test
    void shouldRejectNullAction() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inputHandler.isPressed(null)
        );
    }

    @Test
    void shouldResetAllActions() {

        inputHandler.onAction(
                "hollowmaze.action.MOVE_FORWARD",
                true,
                0f
        );

        inputHandler.onAction(
                "hollowmaze.action.INTERACT",
                true,
                0f
        );

        inputHandler.reset();

        for (InputAction action : InputAction.values()) {
            assertFalse(inputHandler.isPressed(action));
        }
    }

    @Test
    void shouldRemoveMappingsWhenDestroyed() {

        inputHandler.destroy();

        for (InputAction action : InputAction.values()) {

            String mappingName =
                    "hollowmaze.action." + action.name();

            assertFalse(inputManager.hasMapping(mappingName));
        }

        assertFalse(inputHandler.isInitialized());
    }

    @Test
    void shouldAllowDestroyingMoreThanOnce() {

        assertDoesNotThrow(() -> {
            inputHandler.destroy();
            inputHandler.destroy();
        });
    }

    @Test
    void shouldRejectDuplicateMappings() {

        assertThrows(
                IllegalStateException.class,
                () -> new GameInputHandler(
                        inputManager,
                        inputBindings
                )
        );
    }
}