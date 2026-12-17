
package com.hollowmaze.core;

import com.jme3.app.state.AppStateManager;
import com.jme3.asset.AssetManager;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.renderer.Camera;
import com.jme3.renderer.ViewPort;
import com.jme3.math.Vector3f;
import com.jme3.scene.Node;
import com.hollowmaze.systems.noise.NoiseEventType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class GameContextTest {

    private AssetManager assetManager;
    private InputManager inputManager;
    private Camera camera;
    private AppStateManager stateManager;
    private Node rootNode;
    private ViewPort viewPort;
    private GameErrorHandler errorHandler;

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

        rootNode = new Node("TestRootNode");

        viewPort = new ViewPort("TestViewPort", camera);

        errorHandler = new GameErrorHandler();
    }

    private GameContext createContext() {

        return new GameContext(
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
    void shouldRejectNullAssetManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        null,
                        inputManager,
                        camera,
                        stateManager,
                        rootNode,
                        viewPort,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullInputManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        null,
                        camera,
                        stateManager,
                        rootNode,
                        viewPort,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullCamera() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        inputManager,
                        null,
                        stateManager,
                        rootNode,
                        viewPort,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullStateManager() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        inputManager,
                        camera,
                        null,
                        rootNode,
                        viewPort,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullRootNode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        inputManager,
                        camera,
                        stateManager,
                        null,
                        viewPort,
                        errorHandler
                )
        );
    }

    @Test
    void shouldRejectNullViewPort() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        inputManager,
                        camera,
                        stateManager,
                        rootNode,
                        null,
                        errorHandler
                )
        );
    }

    @Test
    void shouldReturnAllDependencies() {

        GameContext context = createContext();

        assertSame(assetManager, context.getAssetManager());
        assertSame(inputManager, context.getInputManager());
        assertSame(camera, context.getCamera());
        assertSame(stateManager, context.getStateManager());
        assertSame(rootNode, context.getRootNode());
        assertSame(viewPort, context.getViewPort());
    }

    @Test
    void shouldExposeOneSharedNoiseEventDispatcher() {

        GameContext context = createContext();

        assertNotNull(context.getNoiseEventDispatcher());
        assertSame(
                context.getNoiseEventDispatcher(),
                context.getNoiseEventDispatcher()
        );
    }

    @Test
    void shouldReleaseNoiseEventDispatcherWhenDestroyed() {

        GameContext context = createContext();
        AtomicInteger receivedEvents = new AtomicInteger();
        context.getNoiseEventDispatcher().addListener(
                event -> receivedEvents.incrementAndGet()
        );
        context.getNoiseEventDispatcher().publish(
                NoiseEventType.FOOTSTEP, 10f, 5f, Vector3f.ZERO, 0.2f
        );

        assertEquals(1, context.getNoiseEventDispatcher().getPendingEventCount());
        assertEquals(2, context.getNoiseEventDispatcher().getListenerCount());

        context.destroy();

        assertEquals(0, context.getNoiseEventDispatcher().getPendingEventCount());
        assertEquals(0, context.getNoiseEventDispatcher().getListenerCount());
    }


    @Test
    void shouldExposeOneSharedNoiseEventRegistry() {
        GameContext context = createContext();

        assertNotNull(context.getNoiseEventRegistry());
        assertSame(
                context.getNoiseEventRegistry(),
                context.getNoiseEventRegistry()
        );
    }

    @Test
    void shouldRegisterPublishedEventsAutomatically() {
        GameContext context = createContext();

        context.getNoiseEventDispatcher().publish(
                NoiseEventType.FOOTSTEP, 18f, 6f, Vector3f.ZERO, 0.2f
        );

        assertEquals(1, context.getNoiseEventRegistry().getActiveEventCount());
    }

    @Test
    void shouldAdvanceEventLifetimeThroughContext() {
        GameContext context = createContext();
        context.getNoiseEventDispatcher().publish(
                NoiseEventType.FOOTSTEP, 18f, 6f, Vector3f.ZERO, 0.2f
        );

        context.updateNoiseEvents(0.1f);
        assertEquals(1, context.getNoiseEventRegistry().getActiveEventCount());

        context.updateNoiseEvents(0.11f);
        assertEquals(0, context.getNoiseEventRegistry().getActiveEventCount());
    }


    @Test
    void shouldDiscardPendingEventsWithoutClearingActiveRegistry() {
        GameContext context = createContext();
        context.getNoiseEventDispatcher().publish(
                NoiseEventType.FOOTSTEP, 18f, 6f, Vector3f.ZERO, 0.2f
        );

        assertEquals(1, context.getNoiseEventDispatcher().getPendingEventCount());
        assertEquals(1, context.getNoiseEventRegistry().getActiveEventCount());

        context.discardPendingNoiseEvents();

        assertEquals(0, context.getNoiseEventDispatcher().getPendingEventCount());
        assertEquals(1, context.getNoiseEventRegistry().getActiveEventCount());
    }

    @Test
    void shouldRejectDiscardingPendingEventsAfterDestroy() {
        GameContext context = createContext();
        context.destroy();

        assertThrows(IllegalStateException.class,
                context::discardPendingNoiseEvents);
    }

    @Test
    void shouldClearNoiseEventRegistryWhenDestroyed() {
        GameContext context = createContext();
        context.getNoiseEventDispatcher().publish(
                NoiseEventType.FOOTSTEP, 18f, 6f, Vector3f.ZERO, 1f
        );
        assertEquals(1, context.getNoiseEventRegistry().getActiveEventCount());

        context.destroy();

        assertEquals(0, context.getNoiseEventRegistry().getActiveEventCount());
    }

    @Test
    void shouldRejectNoiseEventUpdatesAfterContextIsDestroyed() {
        GameContext context = createContext();
        context.destroy();

        assertThrows(
                IllegalStateException.class,
                () -> context.updateNoiseEvents(0.1f)
        );
    }

    @Test
    void shouldRejectNullErrorHandler() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new GameContext(
                        assetManager,
                        inputManager,
                        camera,
                        stateManager,
                        rootNode,
                        viewPort,
                        null
                )
        );
    }

    @Test
    void shouldReturnErrorHandler() {

        GameContext context = createContext();

        assertSame(
                errorHandler,
                context.getErrorHandler()
        );
    }
}
