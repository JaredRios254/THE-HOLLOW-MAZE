
package com.hollowmaze.core;

import com.jme3.app.SimpleApplication;
import com.jme3.app.state.AppState;
import com.jme3.app.state.AppStateManager;
import com.jme3.app.state.BaseAppState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStateControllerTest {

    private TestApplication application;
    private AppStateManager manager;
    private GameStateController controller;

    @BeforeEach
    void setUp() {
        application = new TestApplication();
        manager = application.getStateManager();
        controller = new GameStateController(manager);
    }

    @Test
    void constructorRejectsNullManager() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new GameStateController(null)
        );
    }

    @Test
    void startsWithoutActiveState() {
        assertFalse(controller.hasActiveState());
        assertNull(controller.getActiveState());
    }

    @Test
    void deactivateWithNoActiveStateDoesNothing() {
        assertDoesNotThrow(controller::deactivateCurrent);

        assertFalse(controller.hasActiveState());
        assertNull(controller.getActiveState());
    }

    @Test
    void activateRegistersAndEnablesState() {
        TestState state = new TestState();

        controller.activate(state);
        manager.update(0f);

        assertSame(state, controller.getActiveState());
        assertTrue(controller.hasActiveState());
        assertEquals(1, state.initializeCount);
        assertEquals(1, state.enableCount);
    }

    @Test
    void activatingSameStateDoesNotDuplicateIt() {
        TestState state = new TestState();

        controller.activate(state);
        controller.activate(state);

        manager.update(0f);

        assertSame(state, controller.getActiveState());
        assertEquals(1, state.initializeCount);
        assertEquals(1, state.enableCount);
    }

    @Test
    void activatingNewStateReplacesPreviousState() {
        TestState firstState = new TestState();
        TestState secondState = new TestState();

        controller.activate(firstState);
        manager.update(0f);

        assertEquals(1, firstState.initializeCount);
        assertEquals(1, firstState.enableCount);

        controller.activate(secondState);
        manager.update(0f);

        assertSame(secondState, controller.getActiveState());

        assertEquals(1, firstState.initializeCount);
        assertEquals(1, firstState.enableCount);
        assertEquals(1, firstState.disableCount);
        assertEquals(1, firstState.cleanupCount);

        assertEquals(1, secondState.initializeCount);
        assertEquals(1, secondState.enableCount);
    }

    @Test
    void deactivateRemovesCurrentState() {
        TestState state = new TestState();

        controller.activate(state);
        manager.update(0f);

        assertTrue(controller.hasActiveState());

        controller.deactivateCurrent();
        manager.update(0f);

        assertFalse(controller.hasActiveState());
        assertNull(controller.getActiveState());

        assertEquals(1, state.initializeCount);
        assertEquals(1, state.enableCount);
        assertEquals(1, state.disableCount);
        assertEquals(1, state.cleanupCount);
    }

    @Test
    void activatingNullDoesNotReplaceCurrentState() {
        TestState state = new TestState();

        controller.activate(state);
        manager.update(0f);

        assertThrows(
                IllegalArgumentException.class,
                () -> controller.activate(null)
        );

        assertSame(state, controller.getActiveState());
        assertTrue(controller.hasActiveState());

        assertEquals(1, state.initializeCount);
        assertEquals(1, state.enableCount);
        assertEquals(0, state.cleanupCount);
    }

    private static final class TestApplication extends SimpleApplication {

        private TestApplication() {
            super(new AppState[0]);
        }

        @Override
        public void simpleInitApp() {
            // No se necesita inicializar una ventana para estas pruebas.
        }
    }

    private static final class TestState extends BaseAppState {

        private int initializeCount;
        private int cleanupCount;
        private int enableCount;
        private int disableCount;

        @Override
        protected void initialize(com.jme3.app.Application app) {
            initializeCount++;
        }

        @Override
        protected void cleanup(com.jme3.app.Application app) {
            cleanupCount++;
        }

        @Override
        protected void onEnable() {
            enableCount++;
        }

        @Override
        protected void onDisable() {
            disableCount++;
        }
    }
}