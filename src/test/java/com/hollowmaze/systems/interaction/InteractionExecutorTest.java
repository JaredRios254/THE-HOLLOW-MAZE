package com.hollowmaze.systems.interaction;

import com.hollowmaze.core.GameErrorHandler;
import com.jme3.scene.Geometry;
import com.jme3.scene.shape.Box;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InteractionExecutorTest {

    private InteractionExecutor executor;
    private Geometry geometry;

    @BeforeEach
    void setUp() {
        executor = new InteractionExecutor(new GameErrorHandler());
        geometry = new Geometry("TestObject", new Box(0.2f, 0.2f, 0.2f));
    }

    @Test
    void shouldRejectNullTarget() {
        InteractionResult result = executor.execute(null);
        assertFalse(result.successful());
    }

    @Test
    void shouldExecuteTheDeclaredPrimaryAction() {
        TestInteractable object = new TestInteractable(
                InteractionAction.EXAMINE,
                EnumSet.of(InteractionAction.OPEN, InteractionAction.EXAMINE)
        );
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertTrue(result.successful());
        assertEquals(InteractionAction.EXAMINE, object.executedAction);
    }

    @Test
    void shouldUseDefaultPriorityWhenNoPrimaryActionIsDeclared() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.EXAMINE, InteractionAction.OPEN)
        );
        executor.execute(new InteractionTarget(geometry, object));
        assertEquals(InteractionAction.OPEN, object.executedAction);
    }

    @Test
    void shouldFallbackWhenPrimaryActionIsUnavailable() {
        TestInteractable object = new TestInteractable(
                InteractionAction.PICK_UP,
                EnumSet.of(InteractionAction.EXAMINE, InteractionAction.OPEN)
        );
        executor.execute(new InteractionTarget(geometry, object));
        assertEquals(InteractionAction.OPEN, object.executedAction);
    }

    @Test
    void shouldRejectWhenThereAreNoAvailableActions() {
        TestInteractable object = new TestInteractable(null, EnumSet.noneOf(InteractionAction.class));
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertFalse(result.successful());
        assertNull(object.executedAction);
    }

    @Test
    void shouldRejectWhenNoActionCanCurrentlyBeExecuted() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.OPEN),
                false,
                false,
                false
        );
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertFalse(result.successful());
        assertNull(object.executedAction);
    }

    @Test
    void shouldReturnTheInteractableResult() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.EXAMINE)
        );
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertEquals("Acción ejecutada.", result.message());
    }

    @Test
    void shouldConvertNullResultIntoRejectedResult() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.EXAMINE),
                true,
                false,
                true
        );
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertFalse(result.successful());
    }

    @Test
    void shouldConvertRuntimeExceptionIntoRejectedResult() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.EXAMINE),
                true,
                true,
                false
        );
        InteractionResult result = executor.execute(new InteractionTarget(geometry, object));
        assertFalse(result.successful());
        assertTrue(result.message().contains("problema"));
    }


    @Test
    void shouldExposeTheSamePrimaryActionThatExecutionWillUse() {
        TestInteractable object = new TestInteractable(
                InteractionAction.EXAMINE,
                EnumSet.of(InteractionAction.OPEN, InteractionAction.EXAMINE)
        );

        assertEquals(
                InteractionAction.EXAMINE,
                executor.getActionFor(new InteractionTarget(geometry, object)).orElseThrow()
        );
    }

    @Test
    void shouldExposeTheDefaultPriorityActionWhenNoPrimaryActionExists() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.of(InteractionAction.EXAMINE, InteractionAction.OPEN)
        );

        assertEquals(
                InteractionAction.OPEN,
                executor.getActionFor(new InteractionTarget(geometry, object)).orElseThrow()
        );
    }

    @Test
    void shouldReturnNoPreviewActionForNullTarget() {
        assertTrue(executor.getActionFor(null).isEmpty());
    }

    @Test
    void shouldReturnNoPreviewActionWhenNoActionIsAvailable() {
        TestInteractable object = new TestInteractable(
                null,
                EnumSet.noneOf(InteractionAction.class)
        );

        assertTrue(
                executor.getActionFor(new InteractionTarget(geometry, object)).isEmpty()
        );
    }

    @Test
    void shouldRejectNullErrorHandler() {
        assertThrows(NullPointerException.class, () -> new InteractionExecutor(null));
    }

    private static final class TestInteractable implements Interactable {
        private final InteractionAction primary;
        private final Set<InteractionAction> actions;
        private final boolean allowed;
        private final boolean throwOnInteract;
        private final boolean returnNull;
        private InteractionAction executedAction;

        private TestInteractable(InteractionAction primary, Set<InteractionAction> actions) {
            this(primary, actions, true, false, false);
        }

        private TestInteractable(
                InteractionAction primary,
                Set<InteractionAction> actions,
                boolean allowed,
                boolean throwOnInteract,
                boolean returnNull
        ) {
            this.primary = primary;
            this.actions = actions;
            this.allowed = allowed;
            this.throwOnInteract = throwOnInteract;
            this.returnNull = returnNull;
        }

        @Override public String getInteractionId() { return "test-object"; }
        @Override public String getDisplayName() { return "Objeto de prueba"; }
        @Override public float getInteractionDistance() { return 2.5f; }
        @Override public Set<InteractionAction> getAvailableActions() { return actions; }
        @Override public InteractionAction getPrimaryAction() { return primary; }
        @Override public boolean canInteract(InteractionAction action) {
            return allowed && actions.contains(action);
        }
        @Override public InteractionResult interact(InteractionAction action) {
            executedAction = action;
            if (throwOnInteract) throw new IllegalStateException("Fallo simulado.");
            if (returnNull) return null;
            return InteractionResult.success("Acción ejecutada.");
        }
    }
}
