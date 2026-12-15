package com.hollowmaze.input;

import com.jme3.input.KeyInput;
import com.jme3.input.controls.KeyTrigger;
import com.jme3.input.controls.Trigger;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Define las asociaciones entre las acciones
 * del jugador y las teclas físicas.
 *
 * Utiliza el sistema de controles de jMonkeyEngine.
 */
public final class InputBindings {

    private final Map<InputAction, List<Trigger>> bindings;

    public InputBindings() {
        bindings = new EnumMap<>(InputAction.class);

        configureDefaultBindings();
    }

    private void configureDefaultBindings() {

        bindings.put(
                InputAction.MOVE_FORWARD,
                List.of(new KeyTrigger(KeyInput.KEY_W))
        );

        bindings.put(
                InputAction.MOVE_BACKWARD,
                List.of(new KeyTrigger(KeyInput.KEY_S))
        );

        bindings.put(
                InputAction.STRAFE_LEFT,
                List.of(new KeyTrigger(KeyInput.KEY_A))
        );

        bindings.put(
                InputAction.STRAFE_RIGHT,
                List.of(new KeyTrigger(KeyInput.KEY_D))
        );

        bindings.put(
                InputAction.SPRINT,
                List.of(new KeyTrigger(KeyInput.KEY_LSHIFT))
        );

        bindings.put(
                InputAction.INTERACT,
                List.of(new KeyTrigger(KeyInput.KEY_E))
        );

        bindings.put(
                InputAction.PAUSE,
                List.of(new KeyTrigger(KeyInput.KEY_ESCAPE))
        );
    }

    /**
     * Obtiene las teclas asociadas a una acción.
     */
    public List<Trigger> getTriggers(InputAction action) {

        if (action == null) {
            throw new IllegalArgumentException(
                    "La acción no puede ser null."
            );
        }

        List<Trigger> triggers = bindings.get(action);

        if (triggers == null) {
            throw new IllegalArgumentException(
                    "No existen controles para la acción: " + action
            );
        }

        return triggers;
    }

    /**
     * Devuelve las acciones configuradas.
     */
    public Set<InputAction> getActions() {
        return Collections.unmodifiableSet(bindings.keySet());
    }

    /**
     * Comprueba si una acción tiene controles asociados.
     */
    public boolean hasBinding(InputAction action) {

        if (action == null) {
            return false;
        }

        return bindings.containsKey(action);
    }
}