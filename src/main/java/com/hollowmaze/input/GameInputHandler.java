package com.hollowmaze.input;

import com.jme3.input.InputManager;
import com.jme3.input.controls.ActionListener;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/**
 * Gestiona los eventos de entrada del jugador.
 *
 * Traduce los eventos recibidos por jMonkeyEngine
 * a estados de las acciones definidas en InputAction.
 *
 * No controla directamente el movimiento ni las
 * mecánicas del personaje.
 */
public final class GameInputHandler implements ActionListener {

    private static final String MAPPING_PREFIX =
            "hollowmaze.action.";

    private final InputManager inputManager;
    private final InputBindings inputBindings;

    private final Map<InputAction, Boolean> actionStates;
    private final Map<String, InputAction> mappingActions;

    private boolean initialized;

    public GameInputHandler(
            InputManager inputManager,
            InputBindings inputBindings
    ) {
        if (inputManager == null) {
            throw new IllegalArgumentException(
                    "InputManager no puede ser null."
            );
        }

        if (inputBindings == null) {
            throw new IllegalArgumentException(
                    "InputBindings no puede ser null."
            );
        }

        this.inputManager = inputManager;
        this.inputBindings = inputBindings;

        this.actionStates = new EnumMap<>(InputAction.class);
        this.mappingActions = new HashMap<>();

        initialize();
    }

    /**
     * Registra las asociaciones y escucha sus eventos.
     */
    private void initialize() {

        for (InputAction action : inputBindings.getActions()) {

            String mappingName = getMappingName(action);

            if (inputManager.hasMapping(mappingName)) {
                throw new IllegalStateException(
                        "El control ya está registrado: " + mappingName
                );
            }

            inputManager.addMapping(
                    mappingName,
                    inputBindings.getTriggers(action).toArray(
                            new com.jme3.input.controls.Trigger[0]
                    )
            );

            mappingActions.put(mappingName, action);
            actionStates.put(action, false);
        }

        inputManager.addListener(
                this,
                mappingActions.keySet().toArray(new String[0])
        );

        initialized = true;
    }

    /**
     * Recibe los eventos de jMonkeyEngine.
     */
    @Override
    public void onAction(
            String name,
            boolean isPressed,
            float tpf
    ) {
        InputAction action = mappingActions.get(name);

        if (action == null || !initialized) {
            return;
        }

        actionStates.put(action, isPressed);
    }

    /**
     * Comprueba si una acción está siendo mantenida.
     */
    public boolean isPressed(InputAction action) {

        validateAction(action);

        return Boolean.TRUE.equals(actionStates.get(action));
    }

    /**
     * Comprueba si el sistema está inicializado.
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Restablece todas las acciones a su estado inicial.
     */
    public void reset() {

        for (InputAction action : actionStates.keySet()) {
            actionStates.put(action, false);
        }
    }

    /**
     * Elimina los listeners y controles registrados.
     */
    public void destroy() {

        if (!initialized) {
            return;
        }

        inputManager.removeListener(this);

        for (String mappingName : mappingActions.keySet()) {

            if (inputManager.hasMapping(mappingName)) {
                inputManager.deleteMapping(mappingName);
            }
        }

        reset();

        mappingActions.clear();
        initialized = false;
    }

    /**
     * Obtiene el nombre interno de una asociación.
     */
    private String getMappingName(InputAction action) {

        return MAPPING_PREFIX + action.name();
    }

    /**
     * Comprueba que la acción recibida sea válida.
     */
    private void validateAction(InputAction action) {

        if (action == null) {
            throw new IllegalArgumentException(
                    "La acción no puede ser null."
            );
        }

        if (!actionStates.containsKey(action)) {
            throw new IllegalArgumentException(
                    "La acción no está registrada: " + action
            );
        }
    }
}