package com.hollowmaze.world;

import com.hollowmaze.systems.interaction.InteractionAction;
import com.hollowmaze.systems.interaction.InteractionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DevelopmentTestInteractableTest {

    private DevelopmentTestInteractable interactable;

    @BeforeEach
    void setUp() {
        interactable = new DevelopmentTestInteractable();
    }

    @Test
    void shouldExposeStableInteractionIdentity() {
        assertEquals("development.test-cabinet", interactable.getInteractionId());
        assertEquals("Gabinete de prueba", interactable.getDisplayName());
    }

    @Test
    void shouldUseConfiguredInteractionDistance() {
        assertEquals(2.5f, interactable.getInteractionDistance());
    }

    @Test
    void shouldOfferExamineAsItsOnlyAction() {
        assertEquals(1, interactable.getAvailableActions().size());
        assertTrue(interactable.getAvailableActions().contains(InteractionAction.EXAMINE));
        assertEquals(InteractionAction.EXAMINE, interactable.getPrimaryAction());
    }

    @Test
    void shouldAllowOnlyExamine() {
        assertTrue(interactable.canInteract(InteractionAction.EXAMINE));
        assertFalse(interactable.canInteract(InteractionAction.OPEN));
        assertFalse(interactable.canInteract(null));
    }

    @Test
    void shouldCompleteExaminationAndCountIt() {
        InteractionResult result = interactable.interact(InteractionAction.EXAMINE);

        assertTrue(result.successful());
        assertTrue(result.message().contains("Has examinado"));
        assertEquals(1, interactable.getExaminationCount());
    }

    @Test
    void shouldRejectUnsupportedActionWithoutChangingCount() {
        InteractionResult result = interactable.interact(InteractionAction.OPEN);

        assertFalse(result.successful());
        assertEquals(0, interactable.getExaminationCount());
    }

    @Test
    void shouldCountRepeatedExaminations() {
        interactable.interact(InteractionAction.EXAMINE);
        interactable.interact(InteractionAction.EXAMINE);

        assertEquals(2, interactable.getExaminationCount());
    }
}
