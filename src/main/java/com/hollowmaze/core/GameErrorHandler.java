package com.hollowmaze.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Gestiona el registro centralizado de errores
 * durante la ejecución de THE HOLLOW MAZE.
 *
 * Responsabilidades:
 * - Registrar errores con su contexto.
 * - Conservar la información de las excepciones.
 * - Facilitar el diagnóstico de problemas.
 *
 * No sustituye la lógica de recuperación de cada sistema.
 */
public final class GameErrorHandler {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GameErrorHandler.class);

    /**
     * Registra un error junto con el contexto en el que ocurrió.
     *
     * @param context descripción del proceso que falló.
     * @param exception excepción que provocó el error.
     */
    public void reportError(String context, Throwable exception) {

        if (context == null || context.isBlank()) {
            throw new IllegalArgumentException(
                    "El contexto del error no puede estar vacío."
            );
        }

        if (exception == null) {
            throw new IllegalArgumentException(
                    "La excepción no puede ser null."
            );
        }

        LOGGER.error(
                "Se produjo un error durante: {}",
                context,
                exception
        );
    }
}