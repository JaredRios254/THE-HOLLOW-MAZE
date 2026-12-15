package com.hollowmaze.input;

import com.jme3.input.controls.Trigger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InputBindingsTest {

    private InputBindings inputBindings;

    @BeforeEach
    void setUp() {
        inputBindings = new InputBindings();
    }

    @Test
    void shouldCreateDefaultBindings() {
        assertNotNull(inputBindings);
    }

    @Test
    void shouldRegisterAllPlayerActions() {
        assertEquals(
                7,
                inputBindings.getActions().size()
        );
    }

    @Test
    void shouldRegisterMovementActions() {
        assertTrue(
                inputBindings.hasBinding(InputAction.MOVE_FORWARD)
        );

        assertTrue(
                inputBindings.hasBinding(InputAction.MOVE_BACKWARD)
        );

        assertTrue(
                inputBindings.hasBinding(InputAction.STRAFE_LEFT)
        );

        assertTrue(
                inputBindings.hasBinding(InputAction.STRAFE_RIGHT)
        );
    }

    @Test
    void shouldRegisterSprintAction() {
        assertTrue(inputBindings.hasBinding(InputAction.SPRINT));
    }

    @Test
    void shouldRegisterInteractionAction() {
        assertTrue(
                inputBindings.hasBinding(InputAction.INTERACT)
        );
    }

    @Test
    void shouldRegisterPauseAction() {
        assertTrue(
                inputBindings.hasBinding(InputAction.PAUSE)
        );
    }

    @Test
    void shouldReturnTriggersForEveryAction() {

        for (InputAction action : InputAction.values()) {

            List<Trigger> triggers =
                    inputBindings.getTriggers(action);

            assertNotNull(triggers);
            assertFalse(triggers.isEmpty());
        }
    }

    @Test
    void shouldReturnOneDefaultTriggerPerAction() {

        for (InputAction action : InputAction.values()) {

            assertEquals(
                    1,
                    inputBindings.getTriggers(action).size()
            );
        }
    }

    @Test
    void shouldRejectNullAction() {

        assertThrows(
                IllegalArgumentException.class,
                () -> inputBindings.getTriggers(null)
        );
    }

    @Test
    void shouldReturnUnmodifiableActions() {

        Set<InputAction> actions =
                inputBindings.getActions();

        assertThrows(
                UnsupportedOperationException.class,
                () -> actions.clear()
        );
    }

    @Test
    void shouldReportNullActionAsUnbound() {
        assertFalse(inputBindings.hasBinding(null));
    }
}