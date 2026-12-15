package com.hollowmaze.core;

import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.renderer.Camera;
import com.jme3.renderer.ViewPort;
import com.jme3.app.state.AppStateManager;
import com.jme3.scene.Node;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class GameContextResourceTest {

    private AssetManager assetManager;
    private InputManager inputManager;
    private Camera camera;
    private AppStateManager stateManager;
    private Node rootNode;
    private ViewPort viewPort;
    private GameErrorHandler errorHandler;

    private GameContext gameContext;

    @BeforeEach
    void setUp() {
        assetManager = (AssetManager) Proxy.newProxyInstance(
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

        camera = new Camera(1280, 720);
        stateManager = new AppStateManager(null);
        rootNode = new Node("TestRoot");
        viewPort = new ViewPort("TestView", camera);
        errorHandler = new GameErrorHandler();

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

    @Test
    void shouldCreateGameAssetManager() {
        assertNotNull(gameContext.getGameAssetManager());
    }

    @Test
    void shouldReturnSameAssetManagerThroughResourceManager() {
        assertSame(
                assetManager,
                gameContext.getGameAssetManager().getAssetManager()
        );
    }

    @Test
    void shouldReturnSameErrorHandlerThroughResourceManager() {
        assertSame(
                errorHandler,
                gameContext.getGameAssetManager().getErrorHandler()
        );
    }

    @Test
    void shouldReturnSameGameAssetManagerInstance() {
        assertSame(
                gameContext.getGameAssetManager(),
                gameContext.getGameAssetManager()
        );
    }
}