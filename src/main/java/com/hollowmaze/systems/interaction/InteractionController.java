package com.hollowmaze.systems.interaction;

import com.hollowmaze.input.GameInputHandler;
import com.hollowmaze.input.InputAction;

import java.util.Objects;
import java.util.Optional;

/**
 * Coordina detección y ejecución a partir de la entrada del jugador.
 *
 * La acción se ejecuta únicamente en el flanco de pulsación de E. Mantener
 * la tecla presionada no repite la interacción. Cuando el modo de primera
 * persona está desactivado, se limpia la selección y no se ejecutan acciones.
 */
public final class InteractionController {

    private final InteractionSystem interactionSystem;
    private final InteractionExecutor interactionExecutor;
    private final GameInputHandler inputHandler;
    private final InteractionNoiseProcessor noiseProcessor;

    private boolean interactionWasPressed;
    private InteractionResult lastResult;

    public InteractionController(
            InteractionSystem interactionSystem,
            InteractionExecutor interactionExecutor,
            GameInputHandler inputHandler
    ) {
        this(interactionSystem, interactionExecutor, inputHandler, null);
    }

    public InteractionController(
            InteractionSystem interactionSystem,
            InteractionExecutor interactionExecutor,
            GameInputHandler inputHandler,
            InteractionNoiseProcessor noiseProcessor
    ) {
        this.interactionSystem = Objects.requireNonNull(
                interactionSystem,
                "InteractionSystem no puede ser null."
        );
        this.interactionExecutor = Objects.requireNonNull(
                interactionExecutor,
                "InteractionExecutor no puede ser null."
        );
        this.inputHandler = Objects.requireNonNull(
                inputHandler,
                "GameInputHandler no puede ser null."
        );
        this.noiseProcessor = noiseProcessor;
    }

    /** Actualiza la selección y procesa, como máximo, una pulsación nueva. */
    public Optional<InteractionResult> update(boolean interactionEnabled) {
        boolean pressed = inputHandler.isPressed(InputAction.INTERACT);
        boolean justPressed = pressed && !interactionWasPressed;
        interactionWasPressed = pressed;

        if (!interactionEnabled) {
            interactionSystem.clearCurrentTarget();
            return Optional.empty();
        }

        interactionSystem.update();
        if (!justPressed) {
            return Optional.empty();
        }

        InteractionTarget target = interactionSystem.getCurrentTarget().orElse(null);
        lastResult = interactionExecutor.execute(target, noiseProcessor);
        return Optional.of(lastResult);
    }

    public Optional<InteractionResult> getLastResult() {
        return Optional.ofNullable(lastResult);
    }

    public void reset() {
        interactionWasPressed = false;
        lastResult = null;
        interactionSystem.clearCurrentTarget();
    }

    public InteractionSystem getInteractionSystem() {
        return interactionSystem;
    }
}
