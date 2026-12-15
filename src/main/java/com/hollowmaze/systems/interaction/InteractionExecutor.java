package com.hollowmaze.systems.interaction;

import com.hollowmaze.core.GameErrorHandler;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Ejecuta la acción correspondiente al objetivo seleccionado.
 *
 * No detecta objetos ni administra inventarios, documentos o mecanismos.
 * La lógica específica permanece dentro de cada implementación de Interactable
 * o en el sistema especializado al que esta delegue.
 */
public final class InteractionExecutor {

    private static final List<InteractionAction> DEFAULT_ACTION_PRIORITY = List.of(
            InteractionAction.OPEN,
            InteractionAction.CLOSE,
            InteractionAction.PICK_UP,
            InteractionAction.ACTIVATE,
            InteractionAction.INVESTIGATE,
            InteractionAction.EXAMINE,
            InteractionAction.USE
    );

    private final GameErrorHandler errorHandler;

    public InteractionExecutor(GameErrorHandler errorHandler) {
        this.errorHandler = Objects.requireNonNull(
                errorHandler,
                "GameErrorHandler no puede ser null."
        );
    }

    /**
     * Devuelve la acción que se ejecutaría si el jugador pulsara E.
     *
     * La interfaz utiliza este método para mostrar el texto contextual.
     * La resolución es la misma que utiliza execute(), por lo que el indicador
     * no puede anunciar una acción distinta de la que realmente se ejecutará.
     */
    public Optional<InteractionAction> getActionFor(InteractionTarget target) {
        if (target == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(resolveAction(target.getInteractable()));
    }

    /** Ejecuta una interacción sobre el objetivo recibido. */
    public InteractionResult execute(InteractionTarget target) {
        return execute(target, null);
    }

    /**
     * Ejecuta la interacción y, si termina correctamente, procesa su perfil
     * de ruido sin permitir que un fallo secundario del sistema de ruido
     * convierta una acción del objeto ya completada en una acción fallida.
     */
    public InteractionResult execute(
            InteractionTarget target,
            InteractionNoiseProcessor noiseProcessor
    ) {
        if (target == null) {
            return InteractionResult.rejected(
                    "No hay ningún objeto al que puedas acercarte para interactuar."
            );
        }

        InteractionAction action;
        InteractionResult result;
        try {
            action = resolveAction(target.getInteractable());
            if (action == null) {
                return InteractionResult.rejected(
                        "Este objeto no tiene ninguna acción disponible ahora."
                );
            }

            result = target.getInteractable().interact(action);
            if (result == null) {
                IllegalStateException exception = new IllegalStateException(
                        "El objeto devolvió un resultado de interacción null."
                );
                errorHandler.reportError(
                        "Ejecución de interacción: " + target.getInteractionId(),
                        exception
                );
                return InteractionResult.rejected(
                        "No se pudo completar la interacción."
                );
            }
        } catch (RuntimeException exception) {
            errorHandler.reportError(
                    "Ejecución de interacción: " + target.getInteractionId(),
                    exception
            );
            return InteractionResult.rejected(
                    "Ocurrió un problema al intentar interactuar con el objeto."
            );
        }

        if (result.successful() && noiseProcessor != null) {
            try {
                noiseProcessor.process(target, action, result);
            } catch (RuntimeException exception) {
                errorHandler.reportError(
                        "Procesamiento de ruido de interacción: " + target.getInteractionId(),
                        exception
                );
            }
        }
        return result;
    }

    private InteractionAction resolveAction(Interactable interactable) {
        Set<InteractionAction> availableActions = interactable.getAvailableActions();
        if (availableActions == null || availableActions.isEmpty()) {
            return null;
        }

        InteractionAction primaryAction = interactable.getPrimaryAction();
        if (primaryAction != null
                && availableActions.contains(primaryAction)
                && interactable.canInteract(primaryAction)) {
            return primaryAction;
        }

        for (InteractionAction action : DEFAULT_ACTION_PRIORITY) {
            if (availableActions.contains(action) && interactable.canInteract(action)) {
                return action;
            }
        }
        return null;
    }
}
