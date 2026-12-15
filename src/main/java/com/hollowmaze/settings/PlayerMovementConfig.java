package com.hollowmaze.settings;

/**
 * Configuración centralizada de las velocidades del jugador.
 *
 * Los valores se expresan en una escala porcentual de 0 a 100.
 * El 100 equivale a 5 unidades del mundo por segundo.
 */
public record PlayerMovementConfig(
        float forwardSpeedPercent,
        float sprintSpeedPercent,
        float backwardSpeedPercent,
        float strafeSpeedPercent
) {

    private static final float MAX_WORLD_SPEED = 5f;

    public PlayerMovementConfig {
        validateSpeed("avance", forwardSpeedPercent);
        validateSpeed("sprint", sprintSpeedPercent);
        validateSpeed("reversa", backwardSpeedPercent);
        validateSpeed("desplazamiento lateral", strafeSpeedPercent);
    }

    public static PlayerMovementConfig defaultConfig() {
        return new PlayerMovementConfig(
                50f,
                80f,
                30f,
                50f
        );
    }

    /** Convierte un valor de la escala 0–100 a unidades del mundo/segundo. */
    public float toWorldSpeed(float percentage) {
        validateSpeed("velocidad", percentage);
        return MAX_WORLD_SPEED * percentage / 100f;
    }

    private static void validateSpeed(String name, float value) {
        if (!Float.isFinite(value) || value < 0f || value > 100f) {
            throw new IllegalArgumentException(
                    "La velocidad de " + name + " debe estar entre 0 y 100."
            );
        }
    }
}
