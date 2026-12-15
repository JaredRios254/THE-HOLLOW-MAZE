package com.hollowmaze.systems.interaction;

import java.util.Objects;

/**
 * Resultado de ejecutar una acción sobre un objeto interactuable.
 *
 * El sistema de interacción utiliza este resultado para saber si la
 * acción se completó y qué información debe comunicar a otros sistemas.
 * La presentación del mensaje queda a cargo de la interfaz.
 */
public record InteractionResult(boolean successful, String message) {

    public InteractionResult {
        Objects.requireNonNull(message, "El mensaje del resultado no puede ser null.");
    }

    /** Crea el resultado de una interacción completada. */
    public static InteractionResult success(String message) {
        return new InteractionResult(true, message);
    }

    /** Crea el resultado de una interacción rechazada o no completada. */
    public static InteractionResult rejected(String message) {
        return new InteractionResult(false, message);
    }
}
