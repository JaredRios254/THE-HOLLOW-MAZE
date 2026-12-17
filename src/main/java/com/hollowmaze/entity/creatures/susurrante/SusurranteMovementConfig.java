
package com.hollowmaze.entity.creatures.susurrante;

/**
 * Configuración física del desplazamiento de El Susurrante.
 *
 * Los valores de desarrollo son provisionales y podrán ajustarse
 * durante las pruebas de comportamiento.
 */
public record SusurranteMovementConfig(
        float speed,
        float collisionRadius,
        float arrivalTolerance,
        float maxStepDistance
) {

    public SusurranteMovementConfig {
        if (!Float.isFinite(speed) || speed <= 0f) {
            throw new IllegalArgumentException(
                    "La velocidad debe ser positiva y finita."
            );
        }

        if (!Float.isFinite(collisionRadius)
                || collisionRadius <= 0f
                || collisionRadius >= 0.5f) {
            throw new IllegalArgumentException(
                    "El radio debe estar entre 0 y 0.5 unidades."
            );
        }

        if (!Float.isFinite(arrivalTolerance)
                || arrivalTolerance <= 0f) {
            throw new IllegalArgumentException(
                    "La tolerancia de llegada debe ser positiva y finita."
            );
        }

        if (!Float.isFinite(maxStepDistance)
                || maxStepDistance <= 0f) {
            throw new IllegalArgumentException(
                    "La distancia máxima de paso debe ser positiva y finita."
            );
        }
    }

    /**
     * Valores provisionales para probar el movimiento.
     */
    public static SusurranteMovementConfig developmentConfig() {
        return new SusurranteMovementConfig(
                1.8f,
                0.30f,
                0.10f,
                0.025f
        );
    }
}
