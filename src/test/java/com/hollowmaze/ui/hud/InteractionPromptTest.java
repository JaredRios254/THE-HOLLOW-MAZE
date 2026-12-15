package com.hollowmaze.ui.hud;

import com.hollowmaze.systems.interaction.InteractionAction;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InteractionPromptTest {

    @Test
    void shouldLabelExamineAction() {
        assertEquals("EXAMINAR", InteractionPrompt.getActionLabel(InteractionAction.EXAMINE));
    }

    @Test
    void shouldLabelPickupAction() {
        assertEquals("RECOGER", InteractionPrompt.getActionLabel(InteractionAction.PICK_UP));
    }

    @Test
    void shouldLabelOpenAction() {
        assertEquals("ABRIR", InteractionPrompt.getActionLabel(InteractionAction.OPEN));
    }

    @Test
    void shouldLabelCloseAction() {
        assertEquals("CERRAR", InteractionPrompt.getActionLabel(InteractionAction.CLOSE));
    }

    @Test
    void shouldLabelActivateAction() {
        assertEquals("ACTIVAR", InteractionPrompt.getActionLabel(InteractionAction.ACTIVATE));
    }

    @Test
    void shouldLabelInvestigateAction() {
        assertEquals("INVESTIGAR", InteractionPrompt.getActionLabel(InteractionAction.INVESTIGATE));
    }

    @Test
    void shouldLabelUseAction() {
        assertEquals("USAR", InteractionPrompt.getActionLabel(InteractionAction.USE));
    }

    @Test
    void shouldReturnEmptyLabelForNullAction() {
        assertEquals("", InteractionPrompt.getActionLabel(null));
    }
}
