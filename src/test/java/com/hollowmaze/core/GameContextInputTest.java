package com.hollowmaze.core;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;
import com.hollowmaze.input.InputBindings;

import com.jme3.asset.AssetManager;
import com.jme3.app.state.AppStateManager;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.renderer.Camera;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.Node;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class GameContextInputTest {

    private InputManager inputManager;
    private GameContext gameContext;

    @BeforeEach
    void setUp() {

        AssetManager assetManager = (AssetManager)
                Proxy.newProxyInstance(
                        AssetManager.class.getClassLoader(),
                        new Class<?>[]{AssetManager.class},
                        (proxy, method, args) -> null
                );

        inputManager = new InputManager(
                new DummyMouseInput(),
                new DummyKeyInput(),
                null,
                null
        );

        Camera camera = new Camera(1280, 720);
        AppStateManager stateManager = new AppStateManager(null);
        Node rootNode = new Node("TestRoot");
        ViewPort viewPort = new ViewPort("TestView", camera);
        GameErrorHandler errorHandler = new GameErrorHandler();

        gameContext = new GameContext(
                assetManager,
                inputManager,
                camera,
                stateManager,
                rootNode,
                viewPort,
                errorHandler
        );
    }

    @AfterEach
    void tearDown() {

        if (gameContext != null) {
            gameContext.getGameInputHandler().destroy();
        }
    }

    @Test
    void shouldCreateInputBindings() {

        assertNotNull(gameContext.getInputBindings());
    }

    @Test
    void shouldCreateGameInputHandler() {

        assertNotNull(gameContext.getGameInputHandler());
    }

    @Test
    void shouldReturnSameInputBindingsInstance() {

        InputBindings first = gameContext.getInputBindings();
        InputBindings second = gameContext.getInputBindings();

        assertSame(first, second);
    }

    @Test
    void shouldReturnSameGameInputHandlerInstance() {

        GameInputHandler first =
                gameContext.getGameInputHandler();

        GameInputHandler second =
                gameContext.getGameInputHandler();

        assertSame(first, second);
    }

    @Test
    void shouldInitializeInputHandlerAutomatically() {

        assertTrue(
                gameContext.getGameInputHandler().isInitialized()
        );
    }

    @Test
    void shouldRegisterDefaultPlayerControls() {

        for (InputAction action : InputAction.values()) {

            String mappingName =
                    "hollowmaze.action." + action.name();

            assertTrue(inputManager.hasMapping(mappingName));
        }
    }

    @Test
    void shouldInitializeAllActionsAsReleased() {

        for (InputAction action : InputAction.values()) {

            assertFalse(
                    gameContext.getGameInputHandler().isPressed(action)
            );
        }
    }
}