package com.hollowmaze.systems.interaction;

import com.hollowmaze.core.GameErrorHandler;
import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputBindings;
import com.hollowmaze.systems.noise.NoiseAction;
import com.hollowmaze.systems.noise.NoiseEventDispatcher;
import com.hollowmaze.systems.noise.NoiseSystem;
import com.jme3.input.InputManager;
import com.jme3.input.dummy.DummyKeyInput;
import com.jme3.input.dummy.DummyMouseInput;
import com.jme3.math.Vector3f;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Box;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InteractionControllerTest {

    private InputManager inputManager;
    private GameInputHandler inputHandler;
    private Node root;
    private InteractionSystem interactionSystem;
    private InteractionController controller;
    private TestInteractable interactable;

    @BeforeEach
    void setUp() {
        inputManager = new InputManager(new DummyMouseInput(), new DummyKeyInput(), null, null);
        inputHandler = new GameInputHandler(inputManager, new InputBindings());
        root = new Node("World");
        Camera camera = new Camera(1280, 720);
        camera.setLocation(Vector3f.ZERO);
        camera.lookAtDirection(Vector3f.UNIT_Z, Vector3f.UNIT_Y);
        interactionSystem = new InteractionSystem(camera, root);
        controller = new InteractionController(
                interactionSystem,
                new InteractionExecutor(new GameErrorHandler()),
                inputHandler
        );

        Geometry geometry = new Geometry("TestObject", new Box(0.2f, 0.2f, 0.2f));
        geometry.setLocalTranslation(0f, 0f, 2f);
        root.attachChild(geometry);
        root.updateGeometricState();
        interactable = new TestInteractable();
        interactionSystem.registerTarget(geometry, interactable);
    }

    @AfterEach
    void tearDown() {
        inputHandler.destroy();
    }

    @Test
    void shouldDetectTargetWithoutExecutingWhenKeyIsReleased() {
        controller.update(true);
        assertTrue(interactionSystem.getCurrentTarget().isPresent());
        assertEquals(0, interactable.executionCount);
    }

    @Test
    void shouldExecuteOnceWhenInteractKeyIsPressed() {
        pressInteract(true);
        assertTrue(controller.update(true).orElseThrow().successful());
        assertEquals(1, interactable.executionCount);
    }

    @Test
    void shouldNotRepeatWhileInteractKeyRemainsPressed() {
        pressInteract(true);
        controller.update(true);
        controller.update(true);
        controller.update(true);
        assertEquals(1, interactable.executionCount);
    }

    @Test
    void shouldAllowAnotherExecutionAfterKeyIsReleasedAndPressedAgain() {
        pressInteract(true);
        controller.update(true);
        pressInteract(false);
        controller.update(true);
        pressInteract(true);
        controller.update(true);
        assertEquals(2, interactable.executionCount);
    }

    @Test
    void shouldNotExecuteWhenInteractionIsDisabled() {
        pressInteract(true);
        assertTrue(controller.update(false).isEmpty());
        assertEquals(0, interactable.executionCount);
        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
    }

    @Test
    void shouldNotExecuteWhenThereIsNoSelectedTarget() {
        interactionSystem.clearTargets();
        pressInteract(true);
        InteractionResult result = controller.update(true).orElseThrow();
        assertFalse(result.successful());
        assertEquals(0, interactable.executionCount);
    }

    @Test
    void shouldApplyDeclaredNoiseProfileAfterSuccessfulInteraction() {
        NoiseSystem noiseSystem = new NoiseSystem();
        InteractionNoiseProcessor processor = new InteractionNoiseProcessor(
                noiseSystem, new NoiseEventDispatcher()
        );
        controller = new InteractionController(
                interactionSystem,
                new InteractionExecutor(new GameErrorHandler()),
                inputHandler,
                processor
        );
        interactable.noiseProfile = InteractionNoiseProfile.meterOnly(
                NoiseAction.OPEN_DRAWER_CAREFULLY, 4f
        );

        pressInteract(true);
        assertTrue(controller.update(true).orElseThrow().successful());
        assertEquals(4f, noiseSystem.getCurrentNoise(), 0.0001f);
    }

    @Test
    void shouldExposeLastExecutionResult() {
        pressInteract(true);
        InteractionResult result = controller.update(true).orElseThrow();
        assertEquals(result, controller.getLastResult().orElseThrow());
    }

    @Test
    void shouldResetSelectionAndPreviousInputState() {
        pressInteract(true);
        controller.update(true);
        controller.reset();
        assertTrue(interactionSystem.getCurrentTarget().isEmpty());
        assertTrue(controller.getLastResult().isEmpty());
    }

    private void pressInteract(boolean pressed) {
        inputHandler.onAction("hollowmaze.action.INTERACT", pressed, 0f);
    }

    private static final class TestInteractable implements Interactable {
        private int executionCount;
        private InteractionNoiseProfile noiseProfile;
        @Override public String getInteractionId() { return "controller-test"; }
        @Override public String getDisplayName() { return "Objeto de prueba"; }
        @Override public float getInteractionDistance() { return 2.5f; }
        @Override public Set<InteractionAction> getAvailableActions() {
            return EnumSet.of(InteractionAction.EXAMINE);
        }
        @Override public InteractionAction getPrimaryAction() { return InteractionAction.EXAMINE; }
        @Override public boolean canInteract(InteractionAction action) {
            return action == InteractionAction.EXAMINE;
        }
        @Override public Optional<InteractionNoiseProfile> getNoiseProfile(InteractionAction action) {
            return Optional.ofNullable(noiseProfile);
        }
        @Override public InteractionResult interact(InteractionAction action) {
            executionCount++;
            return InteractionResult.success("Objeto examinado.");
        }
    }
}
